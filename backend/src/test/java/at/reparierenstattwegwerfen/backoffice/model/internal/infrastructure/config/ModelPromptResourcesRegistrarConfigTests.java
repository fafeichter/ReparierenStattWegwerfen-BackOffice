package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.config;

import org.junit.jupiter.api.Test;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.predicate.RuntimeHintsPredicates;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class ModelPromptResourcesRegistrarConfigTests {

	@Test
	void registersThePromptResourcesForNativeImages() {
		RuntimeHints hints = new RuntimeHints();

		new ModelPromptResourcesRegistrarConfig.Registrar().registerHints(hints, getClass().getClassLoader());

		assertThat(RuntimeHintsPredicates.resource().forResource("ai.prompts/model/model-extraction.txt")).accepts(hints);
	}
}