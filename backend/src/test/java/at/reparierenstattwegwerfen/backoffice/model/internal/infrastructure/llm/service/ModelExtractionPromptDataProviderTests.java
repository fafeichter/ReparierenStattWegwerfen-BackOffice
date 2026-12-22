package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.dto.ModelReferenceData;
import at.reparierenstattwegwerfen.backoffice.promptengine.PromptData;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.util.MimeTypeUtils;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class ModelExtractionPromptDataProviderTests {

	private final ModelAdDownloader adDownloader = mock(ModelAdDownloader.class);
	private final ModelCatalogDataProvider catalogDataProvider = mock(ModelCatalogDataProvider.class);
	private final ObjectMapper objectMapper = JsonMapper.builder().build();
	private final ModelExtractionPromptDataProvider provider =
		new ModelExtractionPromptDataProvider(adDownloader, catalogDataProvider, objectMapper);

	@ParameterizedTest
	@CsvSource({
		"https://www.willhaben.at/iad/Apple-MacBook-Pro-123, MACBOOK",
		"https://www.willhaben.at/iad/IPAD-Air-123, IPAD",
		"https://www.willhaben.at/iad/laptop-123, ALL"
	})
	void loadsTheCatalogOfTheModelTypeRecognizedInTheUrl(String adUrl, ModelCatalogDataProvider.ModelType type) {
		when(adDownloader.downloadAd(adUrl)).thenReturn(new ModelAdPlainText("<p>Ad</p>"));
		when(catalogDataProvider.getModelReferenceData(type))
			.thenReturn(new ModelReferenceData(List.of(), List.of(), List.of(), List.of(), List.of()));

		PromptData data = provider.provide(adUrl);

		verify(catalogDataProvider).getModelReferenceData(type);
		assertThat(data.media()).hasSize(2);
		assertThat(data.media().get(0).getMimeType()).isEqualTo(MimeTypeUtils.TEXT_HTML);
		assertThat(data.media().get(1).getMimeType()).isEqualTo(MimeTypeUtils.APPLICATION_JSON);
	}
}