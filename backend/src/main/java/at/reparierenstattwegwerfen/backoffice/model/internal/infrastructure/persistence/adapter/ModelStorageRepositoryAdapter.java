package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelStorage;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelStorageRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.mapper.ModelItemIdsMapper;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.mapper.ModelPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository.SpringDataModelStorageRepository;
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
@CacheConfig(cacheNames = "modelStorageRepository", keyGenerator = ReferenceDataCache.KEY_GENERATOR)
@RequiredArgsConstructor
public class ModelStorageRepositoryAdapter implements ModelStorageRepository {

	private final SpringDataModelStorageRepository jpaRepository;
	private final ModelPersistenceMapper mapper;

	@Override
	@Cacheable
	public ModelStorage getById(Integer modelStorageId) {
		return mapper.toDomain(jpaRepository.getReferenceById(modelStorageId));
	}

	@Override
	@Cacheable
	public List<ModelStorage> findByModel(Integer modelId) {
		return jpaRepository.getStoragesForModel(modelId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	@Cacheable
	public List<ModelStorage> findByModelAndAppleSilicon(Integer modelId, Integer modelAppleSiliconId) {
		return jpaRepository.getStoragesForModelAndAppleSilicon(modelId, modelAppleSiliconId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	@Cacheable
	public List<ModelStorage> findForMacBooks() {
		return jpaRepository.getStoragesForMacBooks()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	@Cacheable
	public List<ModelStorage> findForIPads() {
		return jpaRepository.getStoragesForIPads()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public Map<Integer, List<Integer>> findIdsByModels(Collection<Integer> modelIds) {
		if (modelIds.isEmpty()) {
			return Map.of();
		}

		return ModelItemIdsMapper.groupByModel(jpaRepository.getStorageIdsForModels(modelIds));
	}
}