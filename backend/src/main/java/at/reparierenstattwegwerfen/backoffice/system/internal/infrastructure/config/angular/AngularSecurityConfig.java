package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.config.angular;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.RequestMatcher;

/**
 * @author Fabian Feichter
 * @since 12.12.2026
 */
@Configuration
public class AngularSecurityConfig {

	/**
	 * Angular deep links like /devices/1: GET requests whose last path segment has no file extension.
	 * Only used in the Angular chain, which runs last, so /api, /ws, /actuator and swagger never reach it.
	 */
	private static final RequestMatcher SPA_ROUTE = request -> {
		if (!HttpMethod.GET.matches(request.getMethod())) {
			return false;
		}

		String path = request.getRequestURI();
		String lastSegment = path.substring(path.lastIndexOf('/') + 1);

		return !lastSegment.contains(".");
	};


	@Bean
	@Order(6)
	public SecurityFilterChain angularFilterChain(HttpSecurity http) {
		return http
			.authorizeHttpRequests(auth -> auth
				.requestMatchers(HttpMethod.GET,
					"/index.html",
					"/favicon.ico",
					"/images/**",
					"/*.js",
					"/*.css")
				.permitAll()
				.requestMatchers(SPA_ROUTE)
				.permitAll()
				.anyRequest()
				.denyAll()
			)
			.build();
	}
}