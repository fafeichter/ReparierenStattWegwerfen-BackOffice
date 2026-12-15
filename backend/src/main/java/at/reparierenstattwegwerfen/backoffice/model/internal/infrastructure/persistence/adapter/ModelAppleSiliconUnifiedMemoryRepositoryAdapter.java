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
	public ModelAppleSiliconUnifiedMemory getUnifiedMemoryById(Integer modelUnifiedMemoryId) {
		return mapper.toDomain(jpaRepository.getReferenceById(modelUnifiedMemoryId));
	}

	@Override
	public List<ModelAppleSiliconUnifiedMemory> getUnifiedMemoriesForModelAndAppleSilicon(Integer modelId, Integer modelAppleSiliconId) {
		return jpaRepository.getUnifiedMemoriesForModelAndAppleSilicon(modelId, modelAppleSiliconId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<ModelAppleSiliconUnifiedMemory> getUnifiedMemoriesForMacBooks() {
		return jpaRepository.getUnifiedMemoriesForMacBooks()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<ModelAppleSiliconUnifiedMemory> getUnifiedMemoriesForIPads() {
		return jpaRepository.getUnifiedMemoriesForIPads()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<ModelAppleSiliconUnifiedMemory> getUnifiedMemoriesForModel(Integer modelId) {
		return jpaRepository.getUnifiedMemoriesForModel(modelId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}
}
