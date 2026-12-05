package at.reparierenstattwegwerfen.backoffice.promptengine;

import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 05.12.2026
 */
@Component
public class NoOpPromptDataProvider implements PromptDataProvider<Object> {

	@Override
	public PromptData provide(Object input) {
		return PromptData.empty();
	}
}