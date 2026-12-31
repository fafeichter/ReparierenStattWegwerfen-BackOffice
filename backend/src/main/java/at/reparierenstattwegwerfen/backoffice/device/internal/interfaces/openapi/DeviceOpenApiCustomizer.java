package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.openapi;

import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceBatteryHealthResponse;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.OpenAPI;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 31.12.2026
 */
@Component
public class DeviceOpenApiCustomizer implements OpenApiCustomizer {

	@Override
	public void customise(OpenAPI openApi) {
		ModelConverters.getInstance(true)
			.readAll(DeviceBatteryHealthResponse.class)
			.forEach(openApi.getComponents()::addSchemas);
	}
}