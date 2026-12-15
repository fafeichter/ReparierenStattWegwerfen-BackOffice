package at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface ModelUseCase {

	ModelDetails getModelDetails(Integer modelId);

	List<ModelSummary> getAllMacBooks();

	List<ModelSummary> getAllIPads();
}