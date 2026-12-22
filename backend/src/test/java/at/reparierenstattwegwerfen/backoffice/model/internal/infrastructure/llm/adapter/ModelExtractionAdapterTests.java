package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.adapter;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.extraction.ModelMatch;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.dto.ModelMatchLlmResponse;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.mapper.ModelMatchMapper;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service.ModelExtractionPrompt;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class ModelExtractionAdapterTests {

	private final ModelExtractionPrompt prompt = mock(ModelExtractionPrompt.class);
	private final ModelMatchMapper mapper = mock(ModelMatchMapper.class);
	private final ModelExtractionAdapter adapter = new ModelExtractionAdapter(prompt, mapper);

	@Test
	void mapsTheAnswerOfTheLlmToTheDomainMatch() {
		ModelMatchLlmResponse response = mock(ModelMatchLlmResponse.class);
		ModelMatch match = mock(ModelMatch.class);
		when(prompt.extractModelFromAd("https://www.willhaben.at/ad")).thenReturn(response);
		when(mapper.toDomain(response)).thenReturn(match);

		assertThat(adapter.extractModelFromAd("https://www.willhaben.at/ad")).isSameAs(match);
	}
}