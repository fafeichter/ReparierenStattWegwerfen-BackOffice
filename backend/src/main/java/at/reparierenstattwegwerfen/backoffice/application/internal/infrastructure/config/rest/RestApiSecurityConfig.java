package at.reparierenstattwegwerfen.backoffice.application.internal.infrastructure.config.rest;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsUtils;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Configuration
public class RestApiSecurityConfig {

	@Bean
	@Order(4)
	@Profile("dev")
	public SecurityFilterChain restApiFilterChain(HttpSecurity http, KeycloakJwtAuthenticationConverter converter) {
		return http
			.securityMatcher("/api/**")
			.cors(Customizer.withDefaults())
			.authorizeHttpRequests(auth -> auth
				.requestMatchers(CorsUtils::isPreFlightRequest)
				.permitAll()
				.anyRequest()
				.authenticated()
			)
			.oauth2ResourceServer(oauth2 -> oauth2
				.jwt(jwt -> jwt.jwtAuthenticationConverter(converter))
			)
			.build();
	}

	@Bean
	@Order(4)
	@Profile("prod")
	public SecurityFilterChain restApiFilterChainProd(HttpSecurity http, KeycloakJwtAuthenticationConverter converter) {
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