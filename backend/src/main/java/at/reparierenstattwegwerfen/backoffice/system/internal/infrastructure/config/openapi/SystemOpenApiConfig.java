package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.config.openapi;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Fabian Feichter
 * @since 22.09.2026
 */
@Configuration
public class SystemOpenApiConfig {

	@Bean
	public GroupedOpenApi applicationOpenApi() {
		return GroupedOpenApi
			.builder()
			.group("system")
			.packagesToScan("at.reparierenstattwegwerfen.backoffice.system.internal.interfaces")
			.build();
	}
}