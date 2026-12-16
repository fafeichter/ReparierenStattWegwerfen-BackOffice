package at.reparierenstattwegwerfen.backoffice.model.internal.application.unifiedmemory;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface ModelUnifiedMemoryUseCase {

	List<NamedIdRef> getUnifiedMemoriesForModelAndAppleSilicon(Integer modelId, Integer appleSiliconId);
}