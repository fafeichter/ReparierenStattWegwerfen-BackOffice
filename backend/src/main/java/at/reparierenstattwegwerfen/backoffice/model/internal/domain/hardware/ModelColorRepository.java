package at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
public interface ModelColorRepository {

	ModelColor getColorById(Integer modelColorId);

	List<ModelColor> getColorsForModel(Integer modelId);

	List<ModelColor> getColorsForMacBooks();

	List<ModelColor> getColorsForIPads();
}