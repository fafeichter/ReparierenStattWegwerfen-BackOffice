package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelSeriesCode;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.entity.ModelColorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

import static at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelSeriesCode.IPADS;
import static at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelSeriesCode.MACBOOKS;

/**
 * @author Fabian Feichter
 * @since 20.06.2026
 */
public interface SpringDataModelColorRepository extends JpaRepository<ModelColorEntity, Integer> {

	@Query("""
		from ModelColorEntity m
		where m.id = :modelColorId
		""")
	ModelColorEntity getColor(Integer modelColorId);

	@Query("""
		select available_color.color
		from ModelAvailableColorEntity available_color
		where available_color.model.id = :modelId
		order by available_color.color.sortOrder
		""")
	List<ModelColorEntity> getColorsForModel(Integer modelId);

	@Query("""
		select available_color.color
		from ModelAvailableColorEntity available_color
		where available_color.model.modelSeries.code in :seriesCodes
		order by available_color.color.sortOrder
		""")
	List<ModelColorEntity> getColorsForSeries(Collection<ModelSeriesCode> seriesCodes);

	default List<ModelColorEntity> getColorsForMacBooks() {
		return getColorsForSeries(MACBOOKS);
	}

	default List<ModelColorEntity> getColorsForIPads() {
		return getColorsForSeries(IPADS);
	}

	@Query("""
		select available_color.model.id, available_color.color.id
		from ModelAvailableColorEntity available_color
		where available_color.model.id in :modelIds
		order by available_color.color.sortOrder
		""")
	List<Object[]> getColorIdsForModels(Collection<Integer> modelIds);
}
