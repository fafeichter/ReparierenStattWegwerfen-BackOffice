package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.config;

import org.junit.jupiter.api.Test;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.predicate.RuntimeHintsPredicates;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class BusinessPartnerPromptResourcesRegistrarConfigTests {

	@Test
	void registersThePromptResourcesForNativeImages() {
		RuntimeHints hints = new RuntimeHints();

		new BusinessPartnerPromptResourcesRegistrarConfig.Registrar().registerHints(hints, getClass().getClassLoader());

		assertThat(RuntimeHintsPredicates.resource().forResource("ai.prompts/businesspartner/address-extraction.txt")).accepts(hints);
	}
}