package at.reparierenstattwegwerfen.backoffice.application.internal.infrastructure.config.actuator;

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
public class ActuatorSecurityConfig {

	@Bean
	@Order(1)
	@Profile("dev")
	public SecurityFilterChain actuatorFilterChain(HttpSecurity http) {
		return http
			.securityMatcher("/actuator/**")
			.authorizeHttpRequests(auth -> auth
				.anyRequest()
				.permitAll()
			)
			.build();
	}

	@Bean
	@Order(1)
	@Profile("prod")
	public SecurityFilterChain actuatorFilterChainProd(HttpSecurity http) {
		return http
			.securityMatcher("/actuator/**")
			.authorizeHttpRequests(auth -> auth
				.requestMatchers("/actuator/health/**")
				.permitAll()
				.anyRequest()
				.denyAll()
			)
			.build();
	}
}