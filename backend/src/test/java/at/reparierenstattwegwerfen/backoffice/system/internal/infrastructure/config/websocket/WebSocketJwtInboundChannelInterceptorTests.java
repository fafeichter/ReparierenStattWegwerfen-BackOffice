package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.config.websocket;

import at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.websocket.WebSocketSessionRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class WebSocketJwtInboundChannelInterceptorTests {

	private static final Instant EXPIRES_AT = Instant.parse("2026-12-21T11:00:00Z");

	private final JwtDecoder jwtDecoder = mock(JwtDecoder.class);
	private final JwtAuthenticationConverter jwtConverter = mock(JwtAuthenticationConverter.class);
	private final WebSocketSessionRegistry registry = mock(WebSocketSessionRegistry.class);
	private final MessageChannel channel = mock(MessageChannel.class);
	private WebSocketJwtInboundChannelInterceptor interceptor;

	private static Jwt jwt(Instant expiresAt) {
		Jwt.Builder builder = Jwt.withTokenValue("token").header("alg", "none").claim("sub", "tester");
		if (expiresAt != null) {
			builder.issuedAt(expiresAt.minusSeconds(300)).expiresAt(expiresAt);
		}
		return builder.build();
	}

	private static StompHeaderAccessor accessor(StompCommand command) {
		StompHeaderAccessor accessor = StompHeaderAccessor.create(command);
		accessor.setSessionId("s1");
		accessor.setLeaveMutable(true);
		return accessor;
	}

	private static Message<?> message(StompHeaderAccessor accessor) {
		return MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
	}

	@BeforeEach
	void setUp() {
		interceptor = new WebSocketJwtInboundChannelInterceptor(jwtDecoder, jwtConverter, registry);
	}

	@Test
	void letsHeartbeatsPass() {
		StompHeaderAccessor heartbeat = StompHeaderAccessor.createForHeartbeat();
		Message<?> message = message(heartbeat);

		assertThat(interceptor.preSend(message, channel)).isSameAs(message);
		verifyNoInteractions(jwtDecoder, registry);
	}

	@Test
	void letsMessagesWithoutStompAccessorPass() {
		Message<?> message = MessageBuilder.withPayload("plain").build();

		assertThat(interceptor.preSend(message, channel)).isSameAs(message);
	}

	@Test
	void authenticatesAConnectWithBearerToken() {
		StompHeaderAccessor accessor = accessor(StompCommand.CONNECT);
		accessor.addNativeHeader("Authorization", "Bearer token");
		Message<?> message = message(accessor);
		Jwt jwt = jwt(EXPIRES_AT);
		UsernamePasswordAuthenticationToken authentication = UsernamePasswordAuthenticationToken.authenticated("tester", null, List.of());
		when(jwtDecoder.decode("token")).thenReturn(jwt);
		when(jwtConverter.convert(jwt)).thenReturn(authentication);

		assertThat(interceptor.preSend(message, channel)).isSameAs(message);

		assertThat(accessor.getUser()).isSameAs(authentication);
		verify(registry).authenticated("s1", EXPIRES_AT);
	}

	@Test
	void acceptsTheStompCommandAndAnyCaseOfTheBearerPrefix() {
		StompHeaderAccessor accessor = accessor(StompCommand.STOMP);
		accessor.addNativeHeader("Authorization", "bearer   token  ");
		Jwt jwt = jwt(EXPIRES_AT);
		when(jwtDecoder.decode("token")).thenReturn(jwt);

		interceptor.preSend(message(accessor), channel);

		verify(registry).authenticated("s1", EXPIRES_AT);
	}

	@Test
	void rejectsAConnectWithoutAuthorizationHeader() {
		Message<?> message = message(accessor(StompCommand.CONNECT));

		assertThatThrownBy(() -> interceptor.preSend(message, channel))
			.isInstanceOf(MessageDeliveryException.class)
			.hasMessageContaining("No JWT in headers");
	}

	@Test
	void rejectsAConnectWithANonBearerAuthorizationHeader() {
		StompHeaderAccessor accessor = accessor(StompCommand.CONNECT);
		accessor.addNativeHeader("Authorization", "Basic dXNlcjpwYXNz");
		Message<?> message = message(accessor);

		assertThatThrownBy(() -> interceptor.preSend(message, channel))
			.isInstanceOf(MessageDeliveryException.class)
			.hasMessageContaining("No JWT in headers");
	}

	@Test
	void rejectsATokenWithoutExpiration() {
		StompHeaderAccessor accessor = accessor(StompCommand.CONNECT);
		accessor.addNativeHeader("Authorization", "Bearer token");
		Message<?> message = message(accessor);
		when(jwtDecoder.decode("token")).thenReturn(jwt(null));

		assertThatThrownBy(() -> interceptor.preSend(message, channel))
			.isInstanceOf(MessageDeliveryException.class)
			.hasMessageContaining("JWT has no expiration date");
		verifyNoInteractions(registry);
	}

	@Test
	void rejectsAnInvalidToken() {
		StompHeaderAccessor accessor = accessor(StompCommand.CONNECT);
		accessor.addNativeHeader("Authorization", "Bearer token");
		Message<?> message = message(accessor);
		JwtException cause = new JwtException("bad signature");
		when(jwtDecoder.decode("token")).thenThrow(cause);

		assertThatThrownBy(() -> interceptor.preSend(message, channel))
			.isInstanceOf(MessageDeliveryException.class)
			.hasMessageContaining("Invalid JWT token")
			.hasCause(cause);
	}

	@Test
	void allowsSubscribingForAnAuthenticatedUser() {
		StompHeaderAccessor accessor = accessor(StompCommand.SUBSCRIBE);
		accessor.setUser(UsernamePasswordAuthenticationToken.authenticated("tester", null, List.of()));
		Message<?> message = message(accessor);

		assertThat(interceptor.preSend(message, channel)).isSameAs(message);
	}

	@Test
	void rejectsSubscribingWithoutUser() {
		Message<?> message = message(accessor(StompCommand.SUBSCRIBE));

		assertThatThrownBy(() -> interceptor.preSend(message, channel))
			.isInstanceOf(MessageDeliveryException.class)
			.hasMessageContaining("Not authorized to subscribe");
	}

	@Test
	void rejectsSubscribingForAnUnauthenticatedUser() {
		StompHeaderAccessor accessor = accessor(StompCommand.SUBSCRIBE);
		Authentication authentication = UsernamePasswordAuthenticationToken.unauthenticated("tester", null);
		accessor.setUser(authentication);
		Message<?> message = message(accessor);

		assertThatThrownBy(() -> interceptor.preSend(message, channel))
			.isInstanceOf(MessageDeliveryException.class)
			.hasMessageContaining("Not authorized to subscribe");
	}

	@Test
	void letsUnsubscribeAndDisconnectPass() {
		Message<?> unsubscribe = message(accessor(StompCommand.UNSUBSCRIBE));
		Message<?> disconnect = message(accessor(StompCommand.DISCONNECT));

		assertThat(interceptor.preSend(unsubscribe, channel)).isSameAs(unsubscribe);
		assertThat(interceptor.preSend(disconnect, channel)).isSameAs(disconnect);
	}

	@Test
	void rejectsClientSendCommands() {
		Message<?> message = message(accessor(StompCommand.SEND));

		assertThatThrownBy(() -> interceptor.preSend(message, channel))
			.isInstanceOf(MessageDeliveryException.class)
			.hasMessageContaining("Clients are not allowed to send messages");
	}
}