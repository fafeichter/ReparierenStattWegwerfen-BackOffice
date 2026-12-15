package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.entity.ModelAppleSiliconUnifiedMemoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 20.06.2026
 */
@Repository
public interface SpringDataModelAppleSiliconUnifiedMemoryRepository extends JpaRepository<ModelAppleSiliconUnifiedMemoryEntity, Integer> {

	@Query("""
		from ModelAppleSiliconUnifiedMemoryEntity memory
		where memory.id = :modelUnifiedMemoryId
		""")
	ModelAppleSiliconUnifiedMemoryEntity getUnifiedMemory(Integer modelUnifiedMemoryId);

	@Query("""
		select available_memory.unifiedMemory
		from ModelSiliconAvailableUnifiedMemoryEntity available_memory
		where available_memory.availableAppleSilicon.model.id = :modelId
		and available_memory.availableAppleSilicon.modelAppleSilicon.id = :appleSiliconId
		order by available_memory.unifiedMemory.sortOrder
		""")
	List<ModelAppleSiliconUnifiedMemoryEntity> getUnifiedMemoriesForModelAndAppleSilicon(Integer modelId, Integer appleSiliconId);

	@Query("""
		select mem.unifiedMemory
		from ModelSiliconAvailableUnifiedMemoryEntity mem
		where mem.availableAppleSilicon.model.modelSeries.id in (1, 2, 3)
		order by mem.unifiedMemory.sortOrder
		""")
	List<ModelAppleSiliconUnifiedMemoryEntity> getUnifiedMemoriesForMacBooks();

	@Query("""
		select mem.unifiedMemory
		from ModelSiliconAvailableUnifiedMemoryEntity mem
		where mem.availableAppleSilicon.model.modelSeries.id in (4, 5)
		order by mem.unifiedMemory.sortOrder
		""")
	List<ModelAppleSiliconUnifiedMemoryEntity> getUnifiedMemoriesForIPads();

	@Query("""
		select available_memory.unifiedMemory
		from ModelSiliconAvailableUnifiedMemoryEntity available_memory
		where available_memory.availableAppleSilicon.model.id = :modelId
		order by available_memory.unifiedMemory.sortOrder
		""")
	List<ModelAppleSiliconUnifiedMemoryEntity> getUnifiedMemoriesForModel(Integer modelId);
}