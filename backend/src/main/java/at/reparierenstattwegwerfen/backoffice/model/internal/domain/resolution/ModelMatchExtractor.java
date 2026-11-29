package at.reparierenstattwegwerfen.backoffice.model.internal.domain.resolution;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeTypeUtils;
import tools.jackson.databind.ObjectMapper;

/**
 * Downloads an ad and asks the AI model to extract the device's specs and reported defect from its text content.
 *
 * @author Fabian Feichter
 * @since 24.06.2026
 */
@Component
@RequiredArgsConstructor
@RegisterReflectionForBinding({
	ModelMatchResponse.class,
	ModelMatchResponse.AlternativeCandidate.class
})
public class ModelMatchExtractor {

	private final ChatClient.Builder aiClientBuilder;
	private final AdDownloader adDownloader;
	private final ModelReferenceDataProvider modelReferenceDataProvider;
	private final ObjectMapper objectMapper;

	@Value("classpath:prompts/model/apple-model-extractor.txt")
	private Resource prompt;

	public ModelMatchResponse extractModelDetails(String adUrl) {
		// 1. Fetch and clean data
		String adText = adDownloader.downloadAd(adUrl).webpageHtml();

		// 3. Determine the correct reference data resource
		ModelReferenceData referenceData = resolveReferenceResource(adUrl);
		byte[] referenceDataJson = objectMapper.writeValueAsBytes(referenceData);

		// 4. Create the message contents (Prompt text + File attachment)
		UserMessage userMessage = UserMessage.builder()
			.text(prompt)
			.media(new Media(MimeTypeUtils.TEXT_HTML, new ByteArrayResource(adText.getBytes())),
				new Media(MimeTypeUtils.APPLICATION_JSON, new ByteArrayResource(referenceDataJson)))
			.build();

		// 5. Call AI service using the UserMessage
		BeanOutputConverter<ModelMatchResponse> output = new BeanOutputConverter<>(ModelMatchResponse.class);
		OpenAiChatOptions chatOptions = OpenAiChatOptions.builder()
			.outputSchema(output.getJsonSchema())
			.build();

		return aiClientBuilder.build()
			.prompt(new Prompt(userMessage, chatOptions))
			.call()
			.entity(ModelMatchResponse.class);
	}

	private ModelReferenceData resolveReferenceResource(String adUrl) {
		ModelReferenceDataProvider.ModelType modelType;
		String adUrlLowerCase = adUrl.toLowerCase();

		if (adUrlLowerCase.contains("macbook")) {
			modelType = ModelReferenceDataProvider.ModelType.MACBOOK;
		} else if (adUrlLowerCase.contains("ipad")) {
			modelType = ModelReferenceDataProvider.ModelType.IPAD;
		} else {
			// Fallback
			modelType = ModelReferenceDataProvider.ModelType.MACBOOK;
		}

		return modelReferenceDataProvider.getModelReferenceData(modelType);
	}
}