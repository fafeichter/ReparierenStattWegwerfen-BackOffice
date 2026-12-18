package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.config.websocket;

import at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.websocket.WebSocketJwtInboundChannelInterceptor;
import at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.websocket.WebSocketSessionRegistry;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportRuntimeHints;
import org.springframework.context.annotation.Lazy;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketTransportRegistration;
import org.springframework.web.socket.handler.WebSocketHandlerDecorator;

/**
 * @author Fabian Feichter
 * @since 08.12.2026
 */
@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
@ImportRuntimeHints(WebSocketConfig.Hints.class)
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

	private static final long HEARTBEAT_INTERVAL_MILLIS = 10_000;

	private final WebSocketJwtInboundChannelInterceptor jwtInboundChannelInterceptor;
	private final WebSocketSessionRegistry webSocketSessionRegistry;

	@Lazy
	@Qualifier("messageBrokerTaskScheduler")
	private final TaskScheduler heartbeatScheduler;

	@Override
	public void registerStompEndpoints(StompEndpointRegistry endpoints) {
		endpoints.addEndpoint("/ws");
	}

	@Override
	public void configureMessageBroker(MessageBrokerRegistry broker) {
		broker.enableSimpleBroker("/topic")
			.setHeartbeatValue(new long[]{HEARTBEAT_INTERVAL_MILLIS, HEARTBEAT_INTERVAL_MILLIS})
			.setTaskScheduler(heartbeatScheduler);
	}

	@Override
	public void configureClientInboundChannel(ChannelRegistration registration) {
		registration.interceptors(jwtInboundChannelInterceptor);
	}

	@Override
	public void configureWebSocketTransport(WebSocketTransportRegistration registration) {
		registration.addDecoratorFactory(handler -> new WebSocketHandlerDecorator(handler) {
			@Override
			public void afterConnectionEstablished(@NonNull WebSocketSession session) throws Exception {
				webSocketSessionRegistry.register(session);
				super.afterConnectionEstablished(session);
			}

			@Override
			public void afterConnectionClosed(@NonNull WebSocketSession session, @NonNull CloseStatus status) throws Exception {
				webSocketSessionRegistry.unregister(session.getId());
				super.afterConnectionClosed(session, status);
			}
		});
	}

	static class Hints implements RuntimeHintsRegistrar {
		@Override
		public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
			hints.proxies().registerJdkProxy(
				AopProxyUtils.completeJdkProxyInterfaces(TaskScheduler.class));
		}
	}
}