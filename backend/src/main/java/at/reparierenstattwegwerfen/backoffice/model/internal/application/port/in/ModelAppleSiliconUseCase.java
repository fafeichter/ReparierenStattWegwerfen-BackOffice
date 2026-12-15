package at.reparierenstattwegwerfen.backoffice.model.internal.application.port.in;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface ModelAppleSiliconUseCase {

	List<NamedIdRef> getAllAppleSiliconsForModel(Integer modelId);
}