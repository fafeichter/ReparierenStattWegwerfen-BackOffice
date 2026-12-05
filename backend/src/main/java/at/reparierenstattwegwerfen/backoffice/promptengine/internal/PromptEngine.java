package at.reparierenstattwegwerfen.backoffice.promptengine.internal;

import at.reparierenstattwegwerfen.backoffice.promptengine.LlmPrompt;
import at.reparierenstattwegwerfen.backoffice.promptengine.PromptData;
import at.reparierenstattwegwerfen.backoffice.promptengine.PromptDataProvider;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * @author Fabian Feichter
 * @since 04.12.2026
 */
@Component
public class PromptEngine {

	private final ApplicationContext applicationContext;
	private final ResourceLoader resourceLoader;
	private final ChatClient chatClient;
	private final Map<String, String> promptCache = new ConcurrentHashMap<>();

	public PromptEngine(ApplicationContext applicationContext, ResourceLoader resourceLoader, ChatClient.Builder builder) {
		this.applicationContext = applicationContext;
		this.resourceLoader = resourceLoader;
		this.chatClient = builder.build();
	}

	@SuppressWarnings("unchecked")
	public <I, O> O execute(Class<?> promptType, I input, Class<O> outputType) {
		LlmPrompt meta = AnnotatedElementUtils.findMergedAnnotation(promptType, LlmPrompt.class);

		if (meta == null) {
			throw new IllegalStateException(promptType.getName() + " is missing @LlmPrompt");
		}

		PromptDataProvider<I> dataProvider = (PromptDataProvider<I>) applicationContext.getBean(meta.dataProvider());
		PromptData promptData = dataProvider.provide(input);

		UserMessage message = UserMessage.builder()
			.text(loadPrompt(meta.promptLocation()))
			.media(promptData.media())
			.build();

		BeanOutputConverter<O> converter = new BeanOutputConverter<>(outputType);
		OpenAiChatOptions options = OpenAiChatOptions.builder()
			.outputSchema(converter.getJsonSchema())
			.build();

		return chatClient.prompt(new Prompt(message, options))
			.call()
			.entity(converter);
	}

	private String loadPrompt(String location) {
		return promptCache.computeIfAbsent(location, loc -> {
			try {
				return resourceLoader.getResource(loc).getContentAsString(UTF_8);
			} catch (IOException e) {
				throw new UncheckedIOException("Cannot load prompt " + loc, e);
			}
		});
	}
}