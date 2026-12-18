package at.reparierenstattwegwerfen.backoffice.promptengine.internal.provider;

import at.reparierenstattwegwerfen.backoffice.promptengine.LlmModel;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 06.12.2026
 */
@Component
@RequiredArgsConstructor
class GeminiLlmProvider implements LlmProvider {

	@Qualifier("geminiChatClient")
	private final ChatClient chatClient;
	private final GoogleGenAiChatModel chatModel;

	@Override
	public LlmModel supports() {
		return LlmModel.GEMINI;
	}

	@Override
	public ChatClient chatClient() {
		return chatClient;
	}

	@Override
	public ChatOptions optionsWithSchema(String jsonSchema) {
		return chatModel.getOptions()
			.mutate()
			.outputSchema(jsonSchema)
			.build();
	}
}