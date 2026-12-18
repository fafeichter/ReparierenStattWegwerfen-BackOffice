package at.reparierenstattwegwerfen.backoffice.promptengine.internal.provider;

import at.reparierenstattwegwerfen.backoffice.promptengine.LlmModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;

/**
 * @author Fabian Feichter
 * @since 06.12.2026
 */
public interface LlmProvider {

	/**
	 * The model key this provider is responsible for.
	 */
	LlmModel supports();

	ChatClient chatClient();

	/**
	 * Default options of this provider, extended with a structured-output JSON schema.
	 */
	ChatOptions optionsWithSchema(String jsonSchema);
}