package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.entity.ModelFeatureEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 12.12.2026
 */
@Repository
public interface SpringDataModelFeatureRepository extends JpaRepository<ModelFeatureEntity, Integer> {

	@Query("""
		select available_feature.feature
		from ModelAvailableFeatureEntity available_feature
		where available_feature.model.id = :modelId
		order by available_feature.feature.sortOrder
		""")
	List<ModelFeatureEntity> getFeaturesForModel(Integer modelId);
}