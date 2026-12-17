package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelSeriesCode;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.entity.ModelStorageEntity;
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
public interface SpringDataModelStorageRepository extends JpaRepository<ModelStorageEntity, Integer> {

	@Query("""
		from ModelStorageEntity m
		where m.id = :modelStorageId
		""")
	ModelStorageEntity getStorage(Integer modelStorageId);

	@Query("""
		select available_storage.storage
		from ModelSiliconAvailableStorageEntity available_storage
		where available_storage.availableAppleSilicon.model.id = :modelId
		order by available_storage.storage.sortOrder
		""")
	List<ModelStorageEntity> getStoragesForModel(Integer modelId);

	@Query("""
		select available_storage.storage
		from ModelSiliconAvailableStorageEntity available_storage
		where available_storage.availableAppleSilicon.model.id = :modelId
		and available_storage.availableAppleSilicon.modelAppleSilicon.id = :appleSiliconId
		order by available_storage.storage.sortOrder
		""")
	List<ModelStorageEntity> getStoragesForModelAndAppleSilicon(Integer modelId, Integer appleSiliconId);

	@Query("""
		select available_storage.storage
		from ModelSiliconAvailableStorageEntity available_storage
		where available_storage.availableAppleSilicon.model.modelSeries.code in :seriesCodes
		order by available_storage.storage.sortOrder
		""")
	List<ModelStorageEntity> getStoragesForSeries(Collection<ModelSeriesCode> seriesCodes);

	default List<ModelStorageEntity> getStoragesForMacBooks() {
		return getStoragesForSeries(MACBOOKS);
	}

	default List<ModelStorageEntity> getStoragesForIPads() {
		return getStoragesForSeries(IPADS);
	}

	@Query("""
		select available_storage.availableAppleSilicon.model.id, available_storage.storage.id
		from ModelSiliconAvailableStorageEntity available_storage
		where available_storage.availableAppleSilicon.model.id in :modelIds
		order by available_storage.storage.sortOrder
		""")
	List<Object[]> getStorageIdsForModels(Collection<Integer> modelIds);
}
