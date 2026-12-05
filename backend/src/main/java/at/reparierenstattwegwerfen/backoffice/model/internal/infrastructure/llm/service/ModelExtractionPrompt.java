package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.model.ModelMatchLlmResponse;
import at.reparierenstattwegwerfen.backoffice.promptengine.AbstractPrompt;
import at.reparierenstattwegwerfen.backoffice.promptengine.LlmModel;
import at.reparierenstattwegwerfen.backoffice.promptengine.LlmPrompt;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 24.06.2026
 */
@Component
@LlmPrompt(
	promptLocation = "classpath:ai.prompts/model/model-extraction.txt",
	dataProvider = ModelExtractionPromptDataProvider.class,
	model = LlmModel.OPENAI
)
@RegisterReflectionForBinding(ModelMatchLlmResponse.class)
public class ModelExtractionPrompt extends AbstractPrompt<String, ModelMatchLlmResponse> {

	public ModelMatchLlmResponse extractModelFromAd(String adUrl) {
		return execute(adUrl);
	}
}