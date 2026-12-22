package at.reparierenstattwegwerfen.backoffice.promptengine.internal.provider;

import at.reparierenstattwegwerfen.backoffice.promptengine.LlmModel;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class OpenAiLlmProviderTests {

	private final ChatClient chatClient = mock(ChatClient.class);
	private final OpenAiChatModel chatModel = mock(OpenAiChatModel.class);
	private final OpenAiLlmProvider provider = new OpenAiLlmProvider(chatClient, chatModel);

	@Test
	void isResponsibleForOpenAi() {
		assertThat(provider.supports()).isEqualTo(LlmModel.OPENAI);
	}

	@Test
	void providesTheConfiguredChatClient() {
		assertThat(provider.chatClient()).isSameAs(chatClient);
	}
}