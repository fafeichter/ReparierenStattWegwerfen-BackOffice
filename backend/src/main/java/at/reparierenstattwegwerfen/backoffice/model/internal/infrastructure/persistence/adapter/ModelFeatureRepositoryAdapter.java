package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelFeature;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelFeatureRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.mapper.ModelPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository.SpringDataModelFeatureRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.ReferenceDataCache;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 12.12.2026
 */
@Repository
@CacheConfig(cacheNames = "modelFeatureRepository", keyGenerator = ReferenceDataCache.KEY_GENERATOR)
@RequiredArgsConstructor
public class ModelFeatureRepositoryAdapter implements ModelFeatureRepository {

	private final SpringDataModelFeatureRepository jpaRepository;
	private final ModelPersistenceMapper mapper;

	@Override
	@Cacheable
	public List<ModelFeature> findByModel(Integer modelId) {
		return jpaRepository.getFeaturesForModel(modelId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}
}