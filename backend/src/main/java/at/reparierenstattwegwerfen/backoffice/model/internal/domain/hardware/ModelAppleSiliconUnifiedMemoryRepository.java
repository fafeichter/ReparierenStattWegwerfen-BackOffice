package at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
public interface ModelAppleSiliconUnifiedMemoryRepository {

	ModelAppleSiliconUnifiedMemory getUnifiedMemoryById(Integer modelUnifiedMemoryId);

	List<ModelAppleSiliconUnifiedMemory> getUnifiedMemoriesForModelAndAppleSilicon(Integer modelId, Integer modelAppleSiliconId);

	List<ModelAppleSiliconUnifiedMemory> getUnifiedMemoriesForMacBooks();

	List<ModelAppleSiliconUnifiedMemory> getUnifiedMemoriesForIPads();

	List<ModelAppleSiliconUnifiedMemory> getUnifiedMemoriesForModel(Integer modelId);
}