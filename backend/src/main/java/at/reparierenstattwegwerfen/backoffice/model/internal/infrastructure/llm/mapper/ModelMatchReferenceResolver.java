package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.mapper;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconUnifiedMemoryRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelColorRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelStorageRepository;
import at.reparierenstattwegwerfen.backoffice.shared.NamedId;
import at.reparierenstattwegwerfen.backoffice.shared.NamedIdDto;
import lombok.RequiredArgsConstructor;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.function.Function;

/**
 * @author Fabian Feichter
 * @since 05.12.2026
 */
@Component
@RequiredArgsConstructor
public class ModelMatchReferenceResolver {

	private final ModelRepository modelRepository;
	private final ModelColorRepository modelColorRepository;
	private final ModelAppleSiliconRepository modelAppleSiliconRepository;
	private final ModelStorageRepository modelStorageRepository;
	private final ModelAppleSiliconUnifiedMemoryRepository memoryRepository;

	@Named("model")
	public NamedIdDto model(Integer id) {
		return lookup(Optional.ofNullable(id), modelRepository::findById);
	}

	@Named("color")
	public NamedIdDto color(Optional<Integer> id) {
		return lookup(id, modelColorRepository::findById);
	}

	@Named("storage")
	public NamedIdDto storage(Optional<Integer> id) {
		return lookup(id, modelStorageRepository::findById);
	}

	@Named("silicon")
	public NamedIdDto silicon(Optional<Integer> id) {
		return lookup(id, modelAppleSiliconRepository::findById);
	}

	@Named("memory")
	public NamedIdDto memory(Optional<Integer> id) {
		return lookup(id, memoryRepository::findById);
	}

	private <T extends NamedId> NamedIdDto lookup(Optional<Integer> id, Function<Integer, Optional<T>> finder) {
		return id.isEmpty() ? null : id.flatMap(finder).map(NamedIdDto::from).orElse(null);
	}
}