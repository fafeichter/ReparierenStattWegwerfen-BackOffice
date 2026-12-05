package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.model.CountryReferenceData;
import at.reparierenstattwegwerfen.backoffice.promptengine.PromptData;
import at.reparierenstattwegwerfen.backoffice.promptengine.PromptDataProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.content.Media;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeTypeUtils;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 05.12.2026
 */
@Component
@RequiredArgsConstructor
class BusinessPartnerAddressExtractionPromptDataProvider implements PromptDataProvider<Resource> {

	private final BusinessPartnerAddressCountriesProvider countryProvider;
	private final ObjectMapper objectMapper;

	@Override
	public PromptData provide(Resource shippingLabel) {
		List<CountryReferenceData> countries = countryProvider.getCountries();
		byte[] countriesJson = objectMapper.writeValueAsBytes(countries);

		return PromptData.of(
			new Media(MimeTypeUtils.IMAGE_JPEG, shippingLabel),
			new Media(MimeTypeUtils.APPLICATION_JSON, new ByteArrayResource(countriesJson))
		);
	}
}