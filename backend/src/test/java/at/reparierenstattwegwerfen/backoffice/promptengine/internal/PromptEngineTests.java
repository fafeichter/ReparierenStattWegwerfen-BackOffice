package at.reparierenstattwegwerfen.backoffice.promptengine.internal;

import at.reparierenstattwegwerfen.backoffice.promptengine.*;
import at.reparierenstattwegwerfen.backoffice.promptengine.internal.provider.LlmProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.DefaultResourceLoader;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class PromptEngineTests {

	static final String PROMPT_LOCATION = "classpath:test.prompts/sample-prompt.txt";

	private final ApplicationContext applicationContext = mock(ApplicationContext.class);
	private final PromptCache promptCache = new PromptCache(new DefaultResourceLoader());
	private final LlmProvider openAiProvider = mock(LlmProvider.class);
	private final ChatClient chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);

	@BeforeEach
	void setUp() {
		when(openAiProvider.supports()).thenReturn(LlmModel.OPENAI);
		when(openAiProvider.chatClient()).thenReturn(chatClient);
		when(openAiProvider.optionsWithSchema(anyString())).thenReturn(mock(ChatOptions.class));
		when(applicationContext.getBean(EmptyDataProvider.class)).thenReturn(new EmptyDataProvider());
	}

	@Test
	void executesThePromptWithTheProviderOfTheConfiguredModel() {
		when(chatClient.prompt(any(Prompt.class)).call().entity(ArgumentMatchers.<BeanOutputConverter<String>>any())).thenReturn("answer");
		clearInvocations(chatClient);
		PromptEngine engine = new PromptEngine(applicationContext, promptCache, List.of(openAiProvider));

		String result = engine.execute(OpenAiPrompt.class, "input", String.class);

		assertThat(result).isEqualTo("answer");
		ArgumentCaptor<Prompt> promptCaptor = ArgumentCaptor.forClass(Prompt.class);
		verify(chatClient).prompt(promptCaptor.capture());
		assertThat(promptCaptor.getValue().getUserMessage().getText()).isEqualTo("Extract the data from the advertisement");
		verify(openAiProvider).optionsWithSchema(anyString());
	}

	@Test
	void rejectsTwoProvidersForTheSameModel() {
		LlmProvider secondProvider = mock(LlmProvider.class);
		when(secondProvider.supports()).thenReturn(LlmModel.OPENAI);

		assertThatThrownBy(() -> new PromptEngine(applicationContext, promptCache, List.of(openAiProvider, secondProvider)))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("Multiple LlmProviders registered for OPENAI");
	}

	@Test
	void rejectsAPromptWithoutAnnotation() {
		PromptEngine engine = new PromptEngine(applicationContext, promptCache, List.of(openAiProvider));

		assertThatThrownBy(() -> engine.execute(UnannotatedPrompt.class, "input", String.class))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("is missing @LlmPrompt");
	}

	@Test
	void rejectsAPromptForAModelWithoutProvider() {
		PromptEngine engine = new PromptEngine(applicationContext, promptCache, List.of(openAiProvider));

		assertThatThrownBy(() -> engine.execute(GeminiPrompt.class, "input", String.class))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("No LlmProvider registered for model GEMINI");
	}

	@LlmPrompt(promptLocation = PROMPT_LOCATION, dataProvider = EmptyDataProvider.class)
	static class OpenAiPrompt extends AbstractPrompt<String, String> {
	}

	@LlmPrompt(promptLocation = PROMPT_LOCATION, dataProvider = EmptyDataProvider.class, model = LlmModel.GEMINI)
	static class GeminiPrompt extends AbstractPrompt<String, String> {
	}

	static class UnannotatedPrompt {
	}

	static class EmptyDataProvider implements PromptDataProvider<String> {

		@Override
		public PromptData provide(String input) {
			return PromptData.empty();
		}
	}
}