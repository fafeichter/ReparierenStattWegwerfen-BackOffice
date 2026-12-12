package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelFeature;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelFeatureRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.mapper.ModelPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository.SpringDataModelFeatureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 12.12.2026
 */
@Repository
@RequiredArgsConstructor
public class ModelFeatureRepositoryAdapter implements ModelFeatureRepository {

	private final SpringDataModelFeatureRepository jpaRepository;
	private final ModelPersistenceMapper mapper;

	@Override
	public List<ModelFeature> getFeaturesForModel(Integer modelId) {
		return jpaRepository.getFeaturesForModel(modelId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}
}