package at.reparierenstattwegwerfen.backoffice.application.internal.infrastructure.config.rest;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Configuration
public class RestApiSecurityConfig {

	@Bean
	@Order(4)
	public SecurityFilterChain restApiFilterChain(HttpSecurity http, KeycloakJwtAuthenticationConverter converter) {
		return http
			.securityMatcher("/api/**")
			.authorizeHttpRequests(auth -> auth
				.anyRequest()
				.authenticated()
			)
			.oauth2ResourceServer(oauth2 -> oauth2
				.jwt(jwt -> jwt.jwtAuthenticationConverter(converter))
			)
			.build();
	}
}