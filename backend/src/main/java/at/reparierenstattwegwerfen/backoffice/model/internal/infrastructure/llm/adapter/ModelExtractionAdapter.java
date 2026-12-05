package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.adapter;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.extraction.ModelExtractionService;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.extraction.ModelMatch;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.mapper.ModelMatchMapper;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service.ModelExtractionPrompt;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 04.12.2026
 */
@Component
@RequiredArgsConstructor
public class ModelExtractionAdapter implements ModelExtractionService {

	private final ModelExtractionPrompt modelExtractionPrompt;
	private final ModelMatchMapper mapper;

	@Override
	public ModelMatch extractModelFromAd(String adUrl) {
		return mapper.toDomain(modelExtractionPrompt.extractModelFromAd(adUrl));
	}
}