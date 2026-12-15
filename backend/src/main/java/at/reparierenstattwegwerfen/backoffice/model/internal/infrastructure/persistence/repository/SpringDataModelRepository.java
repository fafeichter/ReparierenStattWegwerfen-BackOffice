package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.entity.ModelEntity;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.entity.ModelSeriesEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 09.06.2026
 */
@Repository
public interface SpringDataModelRepository extends JpaRepository<ModelEntity, Integer> {

	@Query("""
		select m.technicalSpecsUrl
		from ModelEntity m
		where m.id = :modelId
		""")
	String getTechnicalSpecsUrlByModelId(Integer modelId);

	@Query("""
		select m.modelNumber
		from ModelEntity m
		where m.id = :modelId
		""")
	String getModelNumberByModelId(Integer modelId);

	@Query("""
		select m.modelSeries
		from ModelEntity m
		where m.id = :modelId
		""")
	ModelSeriesEntity getModelSeriesByModelId(Integer modelId);

	@Query("""
		from ModelEntity m
		where m.modelSeries.id in (1, 2, 3)
		order by m.releaseYear asc, m.releaseMonth asc, m.displaySizeExact asc, m.modelSeries.sortOrder
		""")
	List<ModelEntity> findAllMacBooks();

	@Query("""
		from ModelEntity m
		where m.modelSeries.id in (4, 5)
		order by m.releaseYear asc, m.releaseMonth asc, m.displaySizeExact asc, m.modelSeries.sortOrder
		""")
	List<ModelEntity> findAllIPads();
}