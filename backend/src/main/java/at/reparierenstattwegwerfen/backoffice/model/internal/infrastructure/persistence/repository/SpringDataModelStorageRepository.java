package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.entity.ModelStorageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 20.06.2026
 */
@Repository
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
		where available_storage.availableAppleSilicon.model.modelSeries.id in (1, 2, 3)
		order by available_storage.storage.sortOrder
		""")
	List<ModelStorageEntity> getStoragesForMacBooks();

	@Query("""
		select available_storage.storage
		from ModelSiliconAvailableStorageEntity available_storage
		where available_storage.availableAppleSilicon.model.modelSeries.id in (1, 2, 3)
		order by available_storage.storage.sortOrder
		""")
	List<ModelStorageEntity> getStoragesForIPads();
}