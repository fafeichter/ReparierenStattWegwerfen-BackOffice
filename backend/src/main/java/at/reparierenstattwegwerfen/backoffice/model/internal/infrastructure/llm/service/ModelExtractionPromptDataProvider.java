package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.model.ModelReferenceData;
import at.reparierenstattwegwerfen.backoffice.promptengine.PromptData;
import at.reparierenstattwegwerfen.backoffice.promptengine.PromptDataProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.content.Media;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeTypeUtils;
import tools.jackson.databind.ObjectMapper;

import static at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service.ModelCatalogDataProvider.ModelType.*;

/**
 * @author Fabian Feichter
 * @since 04.12.2026
 */
@Component
@RequiredArgsConstructor
class ModelExtractionPromptDataProvider implements PromptDataProvider<String> {

	private final ModelAdDownloader modelAdDataProvider;
	private final ModelCatalogDataProvider modelCatalogDataProvider;
	private final ObjectMapper objectMapper;

	@Override
	public PromptData provide(String adUrl) {
		String adText = modelAdDataProvider.downloadAd(adUrl).text();
		ModelReferenceData referenceData = modelCatalogDataProvider.getModelReferenceData(resolveModelType(adUrl));
		byte[] referenceDataJson = objectMapper.writeValueAsBytes(referenceData);

		return PromptData.of(
			new Media(MimeTypeUtils.TEXT_HTML, new ByteArrayResource(adText.getBytes())),
			new Media(MimeTypeUtils.APPLICATION_JSON, new ByteArrayResource(referenceDataJson))
		);
	}

	private ModelCatalogDataProvider.ModelType resolveModelType(String adUrl) {
		ModelCatalogDataProvider.ModelType modelType;

		if (adUrl.toLowerCase().contains("macbook")) {
			modelType = MACBOOK;
		} else {
			if (adUrl.toLowerCase().contains("ipad")) {
				modelType = IPAD;
			} else {
				// Fallback
				modelType = ALL;
			}
		}

		return modelType;
	}
}