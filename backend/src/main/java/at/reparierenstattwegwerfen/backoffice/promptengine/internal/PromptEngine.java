package at.reparierenstattwegwerfen.backoffice.promptengine.internal;

import at.reparierenstattwegwerfen.backoffice.promptengine.LlmModel;
import at.reparierenstattwegwerfen.backoffice.promptengine.LlmPrompt;
import at.reparierenstattwegwerfen.backoffice.promptengine.PromptData;
import at.reparierenstattwegwerfen.backoffice.promptengine.PromptDataProvider;
import at.reparierenstattwegwerfen.backoffice.promptengine.PromptExecutor;
import at.reparierenstattwegwerfen.backoffice.promptengine.internal.provider.LlmProvider;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * @author Fabian Feichter
 * @since 04.12.2026
 */
@Component
public class PromptEngine implements PromptExecutor {

	private final ApplicationContext applicationContext;
	private final PromptCache promptCache;
	private final Map<LlmModel, LlmProvider> providers = new EnumMap<>(LlmModel.class);

	PromptEngine(ApplicationContext applicationContext, PromptCache promptCache, List<LlmProvider> llmProviders) {
		this.applicationContext = applicationContext;
		this.promptCache = promptCache;

		for (LlmProvider provider : llmProviders) {
			LlmProvider previous = providers.put(provider.supports(), provider);

			if (previous != null) {
				throw new IllegalStateException("Multiple LlmProviders registered for " + provider.supports()
					+ ": " + previous.getClass().getName() + ", " + provider.getClass().getName());
			}
		}
	}

	@Override
	@SuppressWarnings("unchecked")
	public <I, O> O execute(Class<?> promptType, I input, Class<O> outputType) {
		LlmPrompt prompt = AnnotatedElementUtils.findMergedAnnotation(promptType, LlmPrompt.class);

		if (prompt == null) {
			throw new IllegalStateException(promptType.getName() + " is missing @LlmPrompt");
		}

		LlmProvider provider = providers.get(prompt.model());

		if (provider == null) {
			throw new IllegalStateException("No LlmProvider registered for model " + prompt.model());
		}

		PromptDataProvider<I> dataProvider = (PromptDataProvider<I>) applicationContext.getBean(prompt.dataProvider());
		PromptData promptData = dataProvider.provide(input);

		UserMessage message = UserMessage.builder()
			.text(promptCache.loadPrompt(prompt.promptLocation()))
			.media(promptData.media())
			.build();

		BeanOutputConverter<O> converter = new BeanOutputConverter<>(outputType);
		ChatOptions chatOptions = provider.optionsWithSchema(converter.getJsonSchema());

		return provider.chatClient()
			.prompt(new Prompt(message, chatOptions))
			.call()
			.entity(converter);
	}
}