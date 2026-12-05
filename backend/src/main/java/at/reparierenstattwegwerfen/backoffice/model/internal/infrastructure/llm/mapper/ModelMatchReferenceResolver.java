package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.mapper;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconUnifiedMemoryRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelColorRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelStorageRepository;
import at.reparierenstattwegwerfen.backoffice.shared.NamedIdDto;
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
	public NamedIdDto model(Integer id) {
		return modelRepository.getReferenceById(id);
	}

	@Named("color")
	public NamedIdDto color(Optional<Integer> id) {
		return id.map(modelColorRepository::getReferenceById).orElse(null);
	}

	@Named("storage")
	public NamedIdDto storage(Optional<Integer> id) {
		return id.map(modelStorageRepository::getReferenceById).orElse(null);
	}

	@Named("silicon")
	public NamedIdDto silicon(Optional<Integer> id) {
		return id.map(modelAppleSiliconRepository::getReferenceById).orElse(null);
	}

	@Named("memory")
	public NamedIdDto memory(Optional<Integer> id) {
		return id.map(modelMemoryRepository::getReferenceById).orElse(null);
	}
}