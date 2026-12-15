package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.mapper;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconUnifiedMemoryRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelColorRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelStorageRepository;
import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import lombok.RequiredArgsConstructor;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * @author Fabian Feichter
 * @since 05.12.2026
 */
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ModelMatchReferenceResolver {

	private final ModelRepository modelRepository;
	private final ModelColorRepository modelColorRepository;
	private final ModelAppleSiliconRepository modelAppleSiliconRepository;
	private final ModelStorageRepository modelStorageRepository;
	private final ModelAppleSiliconUnifiedMemoryRepository modelMemoryRepository;

	@Named("model")
	public NamedIdRef model(Integer modelId) {
		return NamedIdRef.from(modelRepository.getModelById(modelId));
	}

	@Named("color")
	public NamedIdRef color(Optional<Integer> modelColorId) {
		return NamedIdRef.from(modelColorId.map(modelColorRepository::getColorById).orElse(null));
	}

	@Named("storage")
	public NamedIdRef storage(Optional<Integer> modelStorageId) {
		return NamedIdRef.from(modelStorageId.map(modelStorageRepository::getStorageById).orElse(null));
	}

	@Named("silicon")
	public NamedIdRef silicon(Optional<Integer> modelAppleSiliconId) {
		return NamedIdRef.from(modelAppleSiliconId.map(modelAppleSiliconRepository::getAppleSiliconById).orElse(null));
	}

	@Named("memory")
	public NamedIdRef memory(Optional<Integer> modelMemoryId) {
		return NamedIdRef.from(modelMemoryId.map(modelMemoryRepository::getUnifiedMemoryById).orElse(null));
	}
}