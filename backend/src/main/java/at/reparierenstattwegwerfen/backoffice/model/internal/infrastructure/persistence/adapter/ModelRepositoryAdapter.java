package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.Model;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelSeries;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.mapper.ModelPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository.SpringDataModelRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.ReferenceDataCache;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
@Repository
@CacheConfig(cacheNames = "modelRepository", keyGenerator = ReferenceDataCache.KEY_GENERATOR)
@RequiredArgsConstructor
public class ModelRepositoryAdapter implements ModelRepository {

	private final SpringDataModelRepository jpaRepository;
	private final ModelPersistenceMapper mapper;

	@Override
	@Cacheable
	public Model getById(Integer modelId) {
		return mapper.toDomain(jpaRepository.getReferenceById(modelId));
	}

	@Override
	@Cacheable
	public List<Model> findAllMacBooks() {
		return jpaRepository.findAllMacBooks()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	@Cacheable
	public List<Model> findAllIPads() {
		return jpaRepository.findAllIPads()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	@Cacheable
	public String getTechnicalSpecsUrl(Integer modelId) {
		return jpaRepository.getTechnicalSpecsUrlByModelId(modelId);
	}

	@Override
	@Cacheable
	public String getModelNumber(Integer modelId) {
		return jpaRepository.getModelNumberByModelId(modelId);
	}

	@Override
	@Cacheable
	public ModelSeries getSeries(Integer modelId) {
		return mapper.toDomain(jpaRepository.getModelSeriesByModelId(modelId));
	}
}