package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.Model;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelSeries;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.mapper.ModelPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository.SpringDataModelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
@Repository
@RequiredArgsConstructor
public class ModelRepositoryAdapter implements ModelRepository {

	private final SpringDataModelRepository jpaRepository;
	private final ModelPersistenceMapper mapper;

	@Override
	public Model getModelById(Integer modelId) {
		return mapper.toDomain(jpaRepository.getReferenceById(modelId));
	}

	@Override
	public List<Model> findAllMacBooks() {
		return jpaRepository.findAllMacBooks()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<Model> findAllIPads() {
		return jpaRepository.findAllIPads()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public String getTechnicalSpecsUrlByModelId(Integer modelId) {
		return jpaRepository.getTechnicalSpecsUrlByModelId(modelId);
	}

	@Override
	public String getModelNumberByModelId(Integer modelId) {
		return jpaRepository.getModelNumberByModelId(modelId);
	}

	@Override
	public ModelSeries getModelSeriesByModelId(Integer modelId) {
		return mapper.toDomain(jpaRepository.getModelSeriesByModelId(modelId));
	}
}
