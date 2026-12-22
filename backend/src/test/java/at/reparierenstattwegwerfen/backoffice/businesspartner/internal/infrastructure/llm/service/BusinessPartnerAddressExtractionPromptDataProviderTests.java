package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.dto.CountryReferenceData;
import at.reparierenstattwegwerfen.backoffice.promptengine.PromptData;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.MimeTypeUtils;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class BusinessPartnerAddressExtractionPromptDataProviderTests {

	private final BusinessPartnerAddressCountriesProvider countriesProvider =
		mock(BusinessPartnerAddressCountriesProvider.class);
	private final BusinessPartnerAddressExtractionPromptDataProvider provider =
		new BusinessPartnerAddressExtractionPromptDataProvider(countriesProvider, JsonMapper.builder().build());

	@Test
	void providesTheShippingLabelAndTheCountriesAsMedia() {
		ByteArrayResource shippingLabel = new ByteArrayResource(new byte[]{1, 2, 3});
		when(countriesProvider.getCountries())
			.thenReturn(List.of(CountryReferenceData.builder().name("Austria").code("AT").build()));

		PromptData data = provider.provide(shippingLabel);

		assertThat(data.media()).hasSize(2);
		assertThat(data.media().get(0).getMimeType()).isEqualTo(MimeTypeUtils.IMAGE_JPEG);
		assertThat(data.media().get(1).getMimeType()).isEqualTo(MimeTypeUtils.APPLICATION_JSON);
	}
}