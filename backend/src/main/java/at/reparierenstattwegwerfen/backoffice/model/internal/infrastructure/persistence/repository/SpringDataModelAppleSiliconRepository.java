package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelSeriesCode;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.entity.ModelAppleSiliconEntity;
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
public interface SpringDataModelAppleSiliconRepository extends JpaRepository<ModelAppleSiliconEntity, Integer> {

	@Query("""
		from ModelAppleSiliconEntity silicon
		where silicon.id = :modelAppleSiliconId
		""")
	ModelAppleSiliconEntity getAppleSilicon(Integer modelAppleSiliconId);

	@Query("""
		select available_silicon.modelAppleSilicon
		from ModelAvailableAppleSiliconEntity available_silicon
		where available_silicon.model.id = :modelId
		order by available_silicon.modelAppleSilicon.sortOrder
		""")
	List<ModelAppleSiliconEntity> getAppleSiliconsForModel(Integer modelId);

	@Query("""
		select available_silicon.modelAppleSilicon
		from ModelAvailableAppleSiliconEntity available_silicon
		where available_silicon.model.modelSeries.code in :seriesCodes
		order by available_silicon.modelAppleSilicon.sortOrder
		""")
	List<ModelAppleSiliconEntity> getAppleSiliconsForSeries(Collection<ModelSeriesCode> seriesCodes);

	default List<ModelAppleSiliconEntity> getAppleSiliconsForMacBooks() {
		return getAppleSiliconsForSeries(MACBOOKS);
	}

	default List<ModelAppleSiliconEntity> getAppleSiliconsForIPads() {
		return getAppleSiliconsForSeries(IPADS);
	}

	@Query("""
		select available_silicon.model.id, available_silicon.modelAppleSilicon.id
		from ModelAvailableAppleSiliconEntity available_silicon
		where available_silicon.model.id in :modelIds
		order by available_silicon.modelAppleSilicon.sortOrder
		""")
	List<Object[]> getAppleSiliconIdsForModels(Collection<Integer> modelIds);
}
