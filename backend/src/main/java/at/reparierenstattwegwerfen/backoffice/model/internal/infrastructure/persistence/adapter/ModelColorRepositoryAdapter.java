package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelColor;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.ModelColorRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.mapper.ModelPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository.SpringDataModelColorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
@Repository
@RequiredArgsConstructor
public class ModelColorRepositoryAdapter implements ModelColorRepository {

	private final SpringDataModelColorRepository jpaRepository;
	private final ModelPersistenceMapper mapper;

	@Override
	public ModelColor getById(Integer modelColorId) {
		return mapper.toDomain(jpaRepository.getReferenceById(modelColorId));
	}

	@Override
	public List<ModelColor> findByModel(Integer modelId) {
		return jpaRepository.getColorsForModel(modelId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<ModelColor> findForMacBooks() {
		return jpaRepository.getColorsForMacBooks()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<ModelColor> findForIPads() {
		return jpaRepository.getColorsForIPads()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}
}