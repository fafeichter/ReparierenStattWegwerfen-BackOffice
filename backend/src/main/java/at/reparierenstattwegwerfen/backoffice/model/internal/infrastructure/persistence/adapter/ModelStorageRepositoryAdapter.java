package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelStorage;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelStorageRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.mapper.ModelPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository.SpringDataModelStorageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
@Repository
@RequiredArgsConstructor
public class ModelStorageRepositoryAdapter implements ModelStorageRepository {

	private final SpringDataModelStorageRepository jpaRepository;
	private final ModelPersistenceMapper mapper;

	@Override
	public ModelStorage getStorageById(Integer modelStorageId) {
		return mapper.toDomain(jpaRepository.getReferenceById(modelStorageId));
	}

	@Override
	public List<ModelStorage> getStoragesForModel(Integer modelId) {
		return jpaRepository.getStoragesForModel(modelId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<ModelStorage> getStoragesForModelAndAppleSilicon(Integer modelId, Integer modelAppleSiliconId) {
		return jpaRepository.getStoragesForModelAndAppleSilicon(modelId, modelAppleSiliconId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<ModelStorage> getStoragesForMacBooks() {
		return jpaRepository.getStoragesForMacBooks()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<ModelStorage> getStoragesForIPads() {
		return jpaRepository.getStoragesForIPads()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}
}
