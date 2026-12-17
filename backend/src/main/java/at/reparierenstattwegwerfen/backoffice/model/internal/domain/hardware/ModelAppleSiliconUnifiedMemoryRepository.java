package at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
public interface ModelAppleSiliconUnifiedMemoryRepository {

	ModelAppleSiliconUnifiedMemory getById(Integer modelUnifiedMemoryId);

	List<ModelAppleSiliconUnifiedMemory> findByModelAndAppleSilicon(Integer modelId, Integer modelAppleSiliconId);

	List<ModelAppleSiliconUnifiedMemory> findForMacBooks();

	List<ModelAppleSiliconUnifiedMemory> findForIPads();

	List<ModelAppleSiliconUnifiedMemory> findByModel(Integer modelId);

	Map<Integer, List<Integer>> findIdsByModels(Collection<Integer> modelIds);
}
