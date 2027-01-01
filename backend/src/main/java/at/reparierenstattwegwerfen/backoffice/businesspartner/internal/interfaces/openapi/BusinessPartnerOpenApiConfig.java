package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.openapi;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Fabian Feichter
 * @since 19.06.2026
 */
@Configuration
public class BusinessPartnerOpenApiConfig {

	@Bean
	public GroupedOpenApi businessPartnerOpenApi(BusinessPartnerOpenApiCustomizer businessPartnerOpenApiCustomizer) {
		return GroupedOpenApi
			.builder()
			.group("businesspartner")
			.packagesToScan("at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.rest")
			.addOpenApiCustomizer(businessPartnerOpenApiCustomizer)
			.build();
	}
}