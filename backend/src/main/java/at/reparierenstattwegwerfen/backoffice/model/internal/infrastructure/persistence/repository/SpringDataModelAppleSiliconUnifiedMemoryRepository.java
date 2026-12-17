package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.ModelSeriesCode;
import at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.entity.ModelAppleSiliconUnifiedMemoryEntity;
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
		where mem.availableAppleSilicon.model.modelSeries.code in :seriesCodes
		order by mem.unifiedMemory.sortOrder
		""")
	List<ModelAppleSiliconUnifiedMemoryEntity> getUnifiedMemoriesForSeries(Collection<ModelSeriesCode> seriesCodes);

	default List<ModelAppleSiliconUnifiedMemoryEntity> getUnifiedMemoriesForMacBooks() {
		return getUnifiedMemoriesForSeries(MACBOOKS);
	}

	default List<ModelAppleSiliconUnifiedMemoryEntity> getUnifiedMemoriesForIPads() {
		return getUnifiedMemoriesForSeries(IPADS);
	}

	@Query("""
		select available_memory.unifiedMemory
		from ModelSiliconAvailableUnifiedMemoryEntity available_memory
		where available_memory.availableAppleSilicon.model.id = :modelId
		order by available_memory.unifiedMemory.sortOrder
		""")
	List<ModelAppleSiliconUnifiedMemoryEntity> getUnifiedMemoriesForModel(Integer modelId);

	@Query("""
		select available_memory.availableAppleSilicon.model.id, available_memory.unifiedMemory.id
		from ModelSiliconAvailableUnifiedMemoryEntity available_memory
		where available_memory.availableAppleSilicon.model.id in :modelIds
		order by available_memory.unifiedMemory.sortOrder
		""")
	List<Object[]> getUnifiedMemoryIdsForModels(Collection<Integer> modelIds);
}
