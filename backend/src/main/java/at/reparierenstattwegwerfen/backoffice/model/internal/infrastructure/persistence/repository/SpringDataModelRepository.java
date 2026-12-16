package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.entity.ModelEntity;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.entity.ModelSeriesEntity;
import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelSeriesCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

import static at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelSeriesCode.IPADS;
import static at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelSeriesCode.MACBOOKS;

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
		where m.modelSeries.code in :seriesCodes
		order by m.releaseYear asc, m.releaseMonth asc, m.displaySizeExact asc, m.modelSeries.sortOrder
		""")
	List<ModelEntity> findAllBySeries(Collection<ModelSeriesCode> seriesCodes);

	default List<ModelEntity> findAllMacBooks() {
		return findAllBySeries(MACBOOKS);
	}

	default List<ModelEntity> findAllIPads() {
		return findAllBySeries(IPADS);
	}
}