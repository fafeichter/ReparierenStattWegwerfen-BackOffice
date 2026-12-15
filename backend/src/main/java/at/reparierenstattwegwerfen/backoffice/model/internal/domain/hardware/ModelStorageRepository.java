package at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
public interface ModelStorageRepository {

	ModelStorage getById(Integer modelStorageId);

	List<ModelStorage> findByModel(Integer modelId);

	List<ModelStorage> findByModelAndAppleSilicon(Integer modelId, Integer modelAppleSiliconId);

	List<ModelStorage> findForMacBooks();

	List<ModelStorage> findForIPads();
}