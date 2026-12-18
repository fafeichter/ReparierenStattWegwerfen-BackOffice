package at.reparierenstattwegwerfen.backoffice.promptengine;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
public interface PromptExecutor {

	<I, O> O execute(Class<?> promptType, I input, Class<O> outputType);
}