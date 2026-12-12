package at.reparierenstattwegwerfen.backoffice.application.internal.infrastructure.config.openapi;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * @author Fabian Feichter
 * @since 12.12.2026
 */
@Configuration
@Profile("dev")
public class OpenApiSecurityConfig {

	@Bean
	@Order(2)
	public SecurityFilterChain openApiFilterChain(HttpSecurity http) {
		return http
			.securityMatcher(
				"/v3/api-docs",
				"/v3/api-docs/**")
			.authorizeHttpRequests(auth -> auth
				.anyRequest()
				.permitAll())
			.build();
	}

}