package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.Model;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelRepository;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.mapper.ModelPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository.SpringDataModelRepository;
import at.reparierenstattwegwerfen.backoffice.shared.NamedIdDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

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
	public Optional<Model> findById(Integer id) {
		return jpaRepository.findById(id).map(mapper::toDomain);
	}

	@Override
	public NamedIdDto getReferenceById(Integer id) {
		return NamedIdDto.from(jpaRepository.getReferenceById(id));
	}

	@Override
	public Model getModel(Integer modelId) {
		return mapper.toDomain(jpaRepository.getModel(modelId));
	}

	@Override
	public Model getModelDetails(Integer modelId) {
		return mapper.toDomainWithDetails(jpaRepository.getModelDetails(modelId));
	}

	@Override
	public List<Model> findAllMacBooks() {
		return jpaRepository.findAllMacBooks()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<Model> findAllMacBooksWithRelations() {
		return jpaRepository.findAllMacBooksWithRelations()
			.stream()
			.map(mapper::toDomainWithDetails)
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
	public List<Model> findAllIPadsWithRelations() {
		return jpaRepository.findAllIPadsWithRelations()
			.stream()
			.map(mapper::toDomainWithDetails)
			.toList();
	}
}
