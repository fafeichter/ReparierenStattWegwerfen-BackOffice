package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconUnifiedMemory;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconUnifiedMemoryRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.mapper.ModelItemIdsMapper;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.mapper.ModelPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository.SpringDataModelAppleSiliconUnifiedMemoryRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.ReferenceDataCache;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
@Repository
@CacheConfig(cacheNames = "modelAppleSiliconUnifiedMemoryRepository", keyGenerator = ReferenceDataCache.KEY_GENERATOR)
@RequiredArgsConstructor
public class ModelAppleSiliconUnifiedMemoryRepositoryAdapter implements ModelAppleSiliconUnifiedMemoryRepository {

	private final SpringDataModelAppleSiliconUnifiedMemoryRepository jpaRepository;
	private final ModelPersistenceMapper mapper;

	@Override
	@Cacheable
	public ModelAppleSiliconUnifiedMemory getById(Integer modelUnifiedMemoryId) {
		return mapper.toDomain(jpaRepository.getReferenceById(modelUnifiedMemoryId));
	}

	@Override
	@Cacheable
	public List<ModelAppleSiliconUnifiedMemory> findByModelAndAppleSilicon(Integer modelId, Integer modelAppleSiliconId) {
		return jpaRepository.getUnifiedMemoriesForModelAndAppleSilicon(modelId, modelAppleSiliconId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	@Cacheable
	public List<ModelAppleSiliconUnifiedMemory> findForMacBooks() {
		return jpaRepository.getUnifiedMemoriesForMacBooks()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	@Cacheable
	public List<ModelAppleSiliconUnifiedMemory> findForIPads() {
		return jpaRepository.getUnifiedMemoriesForIPads()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	@Cacheable
	public List<ModelAppleSiliconUnifiedMemory> findByModel(Integer modelId) {
		return jpaRepository.getUnifiedMemoriesForModel(modelId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public Map<Integer, List<Integer>> findIdsByModels(Collection<Integer> modelIds) {
		if (modelIds.isEmpty()) {
			return Map.of();
		}
		return ModelItemIdsMapper.groupByModel(jpaRepository.getUnifiedMemoryIdsForModels(modelIds));
	}
}
