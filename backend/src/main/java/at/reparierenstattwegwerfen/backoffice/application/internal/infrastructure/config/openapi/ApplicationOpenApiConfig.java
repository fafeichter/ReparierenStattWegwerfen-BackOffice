package at.reparierenstattwegwerfen.backoffice.application.internal.infrastructure.config.openapi;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Fabian Feichter
 * @since 22.09.2026
 */
@Configuration
public class ApplicationOpenApiConfig {

	@Bean
	public GroupedOpenApi applicationOpenApi() {
		return GroupedOpenApi
			.builder()
			.group("application")
			.packagesToScan("at.reparierenstattwegwerfen.backoffice.application.internal.interfaces")
			.build();
	}
}