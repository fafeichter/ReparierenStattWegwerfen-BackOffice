package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconUnifiedMemory;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconUnifiedMemoryRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.mapper.ModelPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository.SpringDataModelAppleSiliconUnifiedMemoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
@Repository
@RequiredArgsConstructor
public class ModelAppleSiliconUnifiedMemoryRepositoryAdapter implements ModelAppleSiliconUnifiedMemoryRepository {

	private final SpringDataModelAppleSiliconUnifiedMemoryRepository jpaRepository;
	private final ModelPersistenceMapper mapper;

	@Override
	public ModelAppleSiliconUnifiedMemory getById(Integer modelUnifiedMemoryId) {
		return mapper.toDomain(jpaRepository.getReferenceById(modelUnifiedMemoryId));
	}

	@Override
	public List<ModelAppleSiliconUnifiedMemory> findByModelAndAppleSilicon(Integer modelId, Integer modelAppleSiliconId) {
		return jpaRepository.getUnifiedMemoriesForModelAndAppleSilicon(modelId, modelAppleSiliconId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<ModelAppleSiliconUnifiedMemory> findForMacBooks() {
		return jpaRepository.getUnifiedMemoriesForMacBooks()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<ModelAppleSiliconUnifiedMemory> findForIPads() {
		return jpaRepository.getUnifiedMemoriesForIPads()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<ModelAppleSiliconUnifiedMemory> findByModel(Integer modelId) {
		return jpaRepository.getUnifiedMemoriesForModel(modelId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}
}