package at.reparierenstattwegwerfen.backoffice.application.internal.infrastructure.config.websocket;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * @author Fabian Feichter
 * @since 12.12.2026
 */
@Configuration
public class WebSocketSecurityConfig {

	@Bean
	@Order(5)
	public SecurityFilterChain webSocketFilterChain(HttpSecurity http) {
		return http
			.securityMatcher("/ws/**")
			.authorizeHttpRequests(auth -> auth
				.anyRequest()
				.permitAll())
			.build();
	}
}