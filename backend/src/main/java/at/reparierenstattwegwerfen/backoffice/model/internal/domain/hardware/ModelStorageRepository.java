package at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
public interface ModelStorageRepository {

	ModelStorage getStorageById(Integer modelStorageId);

	List<ModelStorage> getStoragesForModel(Integer modelId);

	List<ModelStorage> getStoragesForModelAndAppleSilicon(Integer modelId, Integer modelAppleSiliconId);

	List<ModelStorage> getStoragesForMacBooks();

	List<ModelStorage> getStoragesForIPads();
}