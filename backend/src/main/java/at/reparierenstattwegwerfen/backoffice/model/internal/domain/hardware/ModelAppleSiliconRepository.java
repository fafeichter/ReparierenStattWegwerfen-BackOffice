package at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
public interface ModelAppleSiliconRepository {

	ModelAppleSilicon getById(Integer modelAppleSiliconId);

	List<ModelAppleSilicon> findByModel(Integer modelId);

	List<ModelAppleSilicon> findForMacBooks();

	List<ModelAppleSilicon> findForIPads();
}