package at.reparierenstattwegwerfen.backoffice.application.internal.infrastructure.config;

import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.annotation.RegisterReflection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.annotation.web.configurers.SessionManagementConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

/**
 * @author Fabian Feichter
 * @since 12.12.2026
 */
@Configuration
@RegisterReflection(
	classes = HttpSecurity.class,
	memberCategories = MemberCategory.INVOKE_PUBLIC_METHODS
)
public class DefaultHttpSecurityConfig {

	@Bean
	Customizer<CsrfConfigurer<HttpSecurity>> csrf() {
		return AbstractHttpConfigurer::disable;
	}

	@Bean
	Customizer<SessionManagementConfigurer<HttpSecurity>> sessionManagement() {
		return session -> session
			.sessionCreationPolicy(SessionCreationPolicy.STATELESS);
	}
}