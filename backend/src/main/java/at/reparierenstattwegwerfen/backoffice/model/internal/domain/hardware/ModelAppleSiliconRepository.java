package at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
public interface ModelAppleSiliconRepository {

	ModelAppleSilicon getAppleSiliconById(Integer modelAppleSiliconId);

	List<ModelAppleSilicon> getAppleSiliconsForModel(Integer modelId);

	List<ModelAppleSilicon> getAppleSiliconsForMacBooks();

	List<ModelAppleSilicon> getAppleSiliconsForIPads();
}