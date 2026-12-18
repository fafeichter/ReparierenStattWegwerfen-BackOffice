package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.config.openapi;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static org.springdoc.core.utils.Constants.ALL_PATTERN;
import static org.springdoc.core.utils.Constants.DEFAULT_API_DOCS_URL;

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
				DEFAULT_API_DOCS_URL,
				DEFAULT_API_DOCS_URL + ALL_PATTERN)
			.authorizeHttpRequests(auth -> auth
				.anyRequest()
				.permitAll())
			.build();
	}

}