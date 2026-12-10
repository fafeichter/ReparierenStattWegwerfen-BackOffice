package at.reparierenstattwegwerfen.backoffice.application.internal.infrastructure.config;

import at.reparierenstattwegwerfen.backoffice.application.internal.infrastructure.websocket.WebSocketJwtInboundChannelInterceptor;
import at.reparierenstattwegwerfen.backoffice.application.internal.infrastructure.websocket.WebSocketSessionRegistry;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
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

	private final WebSocketJwtInboundChannelInterceptor jwtInboundChangnelInterceptor;
	private final WebSocketSessionRegistry webSocketSessionRegistry;

	@Lazy
	@Qualifier("messageBrokerTaskScheduler")
	private final TaskScheduler heartbeatScheduler;

	@Value("${websocket.allowed-origins:#{null}}")
	private String[] allowedOrigins;

	@Override
	public void registerStompEndpoints(StompEndpointRegistry endpoints) {
		endpoints.addEndpoint("/ws")
			.setAllowedOriginPatterns(allowedOrigins);
	}

	@Override
	public void configureMessageBroker(MessageBrokerRegistry broker) {
		broker.enableSimpleBroker("/topic")
			.setHeartbeatValue(new long[]{10_000, 10_000})
			.setTaskScheduler(heartbeatScheduler);
	}

	@Override
	public void configureClientInboundChannel(ChannelRegistration registration) {
		registration.interceptors(jwtInboundChangnelInterceptor);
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