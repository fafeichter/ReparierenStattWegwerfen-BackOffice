package at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware;

import at.reparierenstattwegwerfen.backoffice.shared.NamedIdDto;

import java.util.List;
import java.util.Optional;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
public interface ModelColorRepository {

	Optional<ModelColor> findById(Integer id);

	NamedIdDto getReferenceById(Integer id);

	ModelColor getColor(Integer modelColorId);

	List<ModelColor> getColorsForModel(Integer modelId);

	List<ModelColor> getColorsForMacbooks();

	List<ModelColor> getColorsForIPads();
}