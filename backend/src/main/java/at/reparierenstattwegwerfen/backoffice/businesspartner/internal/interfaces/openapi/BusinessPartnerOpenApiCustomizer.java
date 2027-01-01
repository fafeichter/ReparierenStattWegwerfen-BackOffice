package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.openapi;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.BusinessPartnerNameResponse;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.OpenAPI;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 01.01.2027
 */
@Component
public class BusinessPartnerOpenApiCustomizer implements OpenApiCustomizer {

	@Override
	public void customise(OpenAPI openApi) {
		ModelConverters.getInstance(true)
			.readAll(BusinessPartnerNameResponse.class)
			.forEach(openApi.getComponents()::addSchemas);
	}
}