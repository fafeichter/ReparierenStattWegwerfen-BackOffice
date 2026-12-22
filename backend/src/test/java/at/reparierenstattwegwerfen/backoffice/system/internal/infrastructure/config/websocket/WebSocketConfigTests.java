package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.config.websocket;

import at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.websocket.WebSocketSessionRegistry;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.TypeReference;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.config.SimpleBrokerRegistration;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketTransportRegistration;
import org.springframework.web.socket.handler.WebSocketHandlerDecoratorFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Answers.RETURNS_SELF;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class WebSocketConfigTests {

	private final WebSocketJwtInboundChannelInterceptor jwtInterceptor = mock(WebSocketJwtInboundChannelInterceptor.class);
	private final WebSocketSessionRegistry sessionRegistry = mock(WebSocketSessionRegistry.class);
	private final TaskScheduler heartbeatScheduler = mock(TaskScheduler.class);
	private final WebSocketConfig config = new WebSocketConfig(jwtInterceptor, sessionRegistry, heartbeatScheduler);

	@Test
	void exposesTheStompEndpoint() {
		StompEndpointRegistry endpoints = mock(StompEndpointRegistry.class);

		config.registerStompEndpoints(endpoints);

		verify(endpoints).addEndpoint("/ws");
	}

	@Test
	void enablesTheSimpleBrokerWithHeartbeatsAndTheScheduler() {
		MessageBrokerRegistry broker = mock(MessageBrokerRegistry.class);
		SimpleBrokerRegistration simpleBroker = mock(SimpleBrokerRegistration.class, RETURNS_SELF);
		when(broker.enableSimpleBroker("/topic")).thenReturn(simpleBroker);

		config.configureMessageBroker(broker);

		verify(simpleBroker).setHeartbeatValue(new long[]{10_000, 10_000});
		verify(simpleBroker).setTaskScheduler(heartbeatScheduler);
	}

	@Test
	void authenticatesInboundMessagesWithTheJwtInterceptor() {
		ChannelRegistration registration = mock(ChannelRegistration.class);

		config.configureClientInboundChannel(registration);

		verify(registration).interceptors(jwtInterceptor);
	}

	@Test
	void registersAndUnregistersSessionsThroughTheHandlerDecorator() throws Exception {
		WebSocketTransportRegistration registration = mock(WebSocketTransportRegistration.class);
		WebSocketHandler delegate = mock(WebSocketHandler.class);
		WebSocketSession session = mock(WebSocketSession.class);
		when(session.getId()).thenReturn("session-1");
		ArgumentCaptor<WebSocketHandlerDecoratorFactory> factory =
			ArgumentCaptor.forClass(WebSocketHandlerDecoratorFactory.class);

		config.configureWebSocketTransport(registration);
		verify(registration).addDecoratorFactory(factory.capture());
		WebSocketHandler decorated = factory.getValue().decorate(delegate);
		decorated.afterConnectionEstablished(session);
		decorated.afterConnectionClosed(session, CloseStatus.NORMAL);

		verify(sessionRegistry).register(session);
		verify(delegate).afterConnectionEstablished(session);
		verify(sessionRegistry).unregister("session-1");
		verify(delegate).afterConnectionClosed(session, CloseStatus.NORMAL);
	}

	@Test
	void registersAProxyHintForTheTaskScheduler() {
		RuntimeHints hints = new RuntimeHints();

		new WebSocketConfig.Hints().registerHints(hints, getClass().getClassLoader());

		assertThat(hints.proxies().jdkProxyHints()).singleElement()
			.satisfies(hint -> assertThat(hint.getProxiedInterfaces()).contains(TypeReference.of(TaskScheduler.class)));
	}
}