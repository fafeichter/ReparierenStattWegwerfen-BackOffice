package at.reparierenstattwegwerfen.backoffice.model.internal.application;

import at.reparierenstattwegwerfen.backoffice.model.ModelUnifiedMemoryDetailsService;
import at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in.ModelUnifiedMemoryUseCase;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconUnifiedMemoryRepository;
import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 09.07.2026
 */
@Service
@RequiredArgsConstructor
public class ModelUnifiedMemoryService implements ModelUnifiedMemoryUseCase, ModelUnifiedMemoryDetailsService {

	private final ModelAppleSiliconUnifiedMemoryRepository modelAppleSiliconUnifiedMemoryRepository;

	@Transactional(readOnly = true)
	@Override
	public List<NamedIdRef> getUnifiedMemoriesForModelAndAppleSilicon(Integer modelId, Integer appleSiliconId) {
		return modelAppleSiliconUnifiedMemoryRepository.getUnifiedMemoriesForModelAndAppleSilicon(modelId, appleSiliconId)
			.stream()
			.map(NamedIdRef::from)
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public NamedIdRef getUnifiedMemory(Integer modelUnifiedMemoryId) {
		return NamedIdRef.from(modelAppleSiliconUnifiedMemoryRepository.getUnifiedMemoryById(modelUnifiedMemoryId));
	}
}