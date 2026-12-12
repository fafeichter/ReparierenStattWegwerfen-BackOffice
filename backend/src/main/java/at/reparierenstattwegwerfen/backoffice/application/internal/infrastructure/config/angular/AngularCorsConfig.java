package at.reparierenstattwegwerfen.backoffice.application.internal.infrastructure.config.angular;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Configuration
@Profile("dev")
public class AngularCorsConfig implements WebMvcConfigurer {

	@Value("${app.httpUrl}")
	private String[] appHttpUrl;

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/api/**")
			.allowedOrigins(appHttpUrl)
			.allowedMethods("*")
			.allowedHeaders("*")
			.allowCredentials(true);
	}
}