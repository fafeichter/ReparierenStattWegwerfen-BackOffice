package at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
public interface ModelColorRepository {

	ModelColor getById(Integer modelColorId);

	List<ModelColor> findByModel(Integer modelId);

	List<ModelColor> findForMacBooks();

	List<ModelColor> findForIPads();

	Map<Integer, List<Integer>> findIdsByModels(Collection<Integer> modelIds);
}
