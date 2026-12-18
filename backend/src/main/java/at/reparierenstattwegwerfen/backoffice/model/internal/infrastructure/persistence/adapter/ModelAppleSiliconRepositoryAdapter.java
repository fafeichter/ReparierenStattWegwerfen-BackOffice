package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSilicon;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelAppleSiliconRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.mapper.ModelItemIdsMapper;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.mapper.ModelPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository.SpringDataModelAppleSiliconRepository;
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
@CacheConfig(cacheNames = "modelAppleSiliconRepository", keyGenerator = ReferenceDataCache.KEY_GENERATOR)
@RequiredArgsConstructor
public class ModelAppleSiliconRepositoryAdapter implements ModelAppleSiliconRepository {

	private final SpringDataModelAppleSiliconRepository jpaRepository;
	private final ModelPersistenceMapper mapper;

	@Override
	@Cacheable
	public ModelAppleSilicon getById(Integer modelAppleSiliconId) {
		return mapper.toDomain(jpaRepository.getReferenceById(modelAppleSiliconId));
	}

	@Override
	@Cacheable
	public List<ModelAppleSilicon> findByModel(Integer modelId) {
		return jpaRepository.getAppleSiliconsForModel(modelId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	@Cacheable
	public List<ModelAppleSilicon> findForMacBooks() {
		return jpaRepository.getAppleSiliconsForMacBooks()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	@Cacheable
	public List<ModelAppleSilicon> findForIPads() {
		return jpaRepository.getAppleSiliconsForIPads()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public Map<Integer, List<Integer>> findIdsByModels(Collection<Integer> modelIds) {
		if (modelIds.isEmpty()) {
			return Map.of();
		}

		return ModelItemIdsMapper.groupByModel(jpaRepository.getAppleSiliconIdsForModels(modelIds));
	}
}