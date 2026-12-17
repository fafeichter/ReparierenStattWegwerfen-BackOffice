package at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
public interface ModelAppleSiliconRepository {

	ModelAppleSilicon getById(Integer modelAppleSiliconId);

	List<ModelAppleSilicon> findByModel(Integer modelId);

	List<ModelAppleSilicon> findForMacBooks();

	List<ModelAppleSilicon> findForIPads();

	Map<Integer, List<Integer>> findIdsByModels(Collection<Integer> modelIds);
}
