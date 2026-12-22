package at.reparierenstattwegwerfen.backoffice.promptengine.internal.provider;

import at.reparierenstattwegwerfen.backoffice.promptengine.LlmModel;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class GeminiLlmProviderTests {

	private final ChatClient chatClient = mock(ChatClient.class);
	private final GoogleGenAiChatModel chatModel = mock(GoogleGenAiChatModel.class);
	private final GeminiLlmProvider provider = new GeminiLlmProvider(chatClient, chatModel);

	@Test
	void isResponsibleForGemini() {
		assertThat(provider.supports()).isEqualTo(LlmModel.GEMINI);
	}

	@Test
	void providesTheConfiguredChatClient() {
		assertThat(provider.chatClient()).isSameAs(chatClient);
	}
}