package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.config.websocket;

import at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.websocket.WebSocketSessionRegistry;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 08.12.2026
 */
@Component
@RequiredArgsConstructor
public class WebSocketJwtInboundChannelInterceptor implements ChannelInterceptor {

	private static final String BEARER_PREFIX = OAuth2AccessToken.TokenType.BEARER.getValue() + " ";

	private final JwtDecoder jwtDecoder;
	private final JwtAuthenticationConverter jwtConverter;
	private final WebSocketSessionRegistry websocketRegistry;

	@Override
	public Message<?> preSend(@NonNull Message<?> message, @NonNull MessageChannel channel) {
		StompHeaderAccessor stompHeaderAccessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

		// Heartbeats
		if (stompHeaderAccessor == null || stompHeaderAccessor.getCommand() == null) {
			return message;
		}

		switch (stompHeaderAccessor.getCommand()) {
			case CONNECT, STOMP -> authenticate(stompHeaderAccessor);
			case SUBSCRIBE -> authorizeSubscribe(stompHeaderAccessor);
			case UNSUBSCRIBE, DISCONNECT -> {
			}
			case SEND -> throw new MessageDeliveryException("Clients are not allowed to send messages");
		}

		return message;
	}

	private void authenticate(StompHeaderAccessor headerAccessor) {
		String authorizationHeader = headerAccessor.getFirstNativeHeader(HttpHeaders.AUTHORIZATION);

		if (authorizationHeader == null || !authorizationHeader.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
			throw new MessageDeliveryException("No JWT in headers");
		}
		try {
			Jwt jwt = jwtDecoder.decode(authorizationHeader.substring(BEARER_PREFIX.length()).trim());

			if (jwt.getExpiresAt() == null) {
				throw new MessageDeliveryException("JWT has no expiration date");
			}

			headerAccessor.setUser(jwtConverter.convert(jwt));
			websocketRegistry.authenticated(headerAccessor.getSessionId(), jwt.getExpiresAt());
		} catch (JwtException exception) {
			MessageDeliveryException failure = new MessageDeliveryException("Invalid JWT token");
			failure.initCause(exception);

			throw failure;
		}
	}

	private void authorizeSubscribe(StompHeaderAccessor acc) {
		if (!(acc.getUser() instanceof Authentication auth) || !auth.isAuthenticated()) {
			throw new MessageDeliveryException("Not authorized to subscribe");
		}
	}
}