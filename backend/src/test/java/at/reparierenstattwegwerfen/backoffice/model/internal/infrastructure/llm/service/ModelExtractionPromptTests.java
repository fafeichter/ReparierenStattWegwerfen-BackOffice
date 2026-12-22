package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.dto.ModelMatchLlmResponse;
import at.reparierenstattwegwerfen.backoffice.promptengine.PromptExecutor;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class ModelExtractionPromptTests {

	private final PromptExecutor executor = mock(PromptExecutor.class);
	private final ModelExtractionPrompt prompt = new ModelExtractionPrompt();

	@Test
	void executesThePromptWithTheAdUrlAndTheMatchResponseType() {
		ModelMatchLlmResponse response = mock(ModelMatchLlmResponse.class);
		ReflectionTestUtils.setField(prompt, "executor", executor);
		when(executor.execute(ModelExtractionPrompt.class, "https://www.willhaben.at/ad", ModelMatchLlmResponse.class))
			.thenReturn(response);

		assertThat(prompt.extractModelFromAd("https://www.willhaben.at/ad")).isSameAs(response);
	}
}