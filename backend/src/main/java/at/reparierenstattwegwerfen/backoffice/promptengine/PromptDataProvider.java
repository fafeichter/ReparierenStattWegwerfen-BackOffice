package at.reparierenstattwegwerfen.backoffice.promptengine;

/**
 * @author Fabian Feichter
 * @since 04.12.2026
 */
public interface PromptDataProvider<I> {

	PromptData provide(I input);
}