package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelColor;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelColorRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.mapper.ModelItemIdsMapper;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.mapper.ModelPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository.SpringDataModelColorRepository;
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
@CacheConfig(cacheNames = "modelColorRepository", keyGenerator = ReferenceDataCache.KEY_GENERATOR)
@RequiredArgsConstructor
public class ModelColorRepositoryAdapter implements ModelColorRepository {

	private final SpringDataModelColorRepository jpaRepository;
	private final ModelPersistenceMapper mapper;

	@Override
	@Cacheable
	public ModelColor getById(Integer modelColorId) {
		return mapper.toDomain(jpaRepository.getReferenceById(modelColorId));
	}

	@Override
	@Cacheable
	public List<ModelColor> findByModel(Integer modelId) {
		return jpaRepository.getColorsForModel(modelId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	@Cacheable
	public List<ModelColor> findForMacBooks() {
		return jpaRepository.getColorsForMacBooks()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	@Cacheable
	public List<ModelColor> findForIPads() {
		return jpaRepository.getColorsForIPads()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public Map<Integer, List<Integer>> findIdsByModels(Collection<Integer> modelIds) {
		if (modelIds.isEmpty()) {
			return Map.of();
		}
		return ModelItemIdsMapper.groupByModel(jpaRepository.getColorIdsForModels(modelIds));
	}
}
