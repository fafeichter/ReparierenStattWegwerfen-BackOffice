package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.config.openapi;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static org.springdoc.core.utils.Constants.*;

/**
 * @author Fabian Feichter
 * @since 12.12.2026
 */
@Configuration
@Profile("dev")
public class SwaggerUiSecurityConfig {

	@Bean
	@Order(3)
	public SecurityFilterChain swaggerFilterChain(HttpSecurity http) {
		return http
			.securityMatcher(
				DEFAULT_SWAGGER_UI_PATH,
				SWAGGER_UI_PREFIX + ALL_PATTERN)
			.authorizeHttpRequests(auth -> auth
				.anyRequest()
				.permitAll())
			.build();
	}

}