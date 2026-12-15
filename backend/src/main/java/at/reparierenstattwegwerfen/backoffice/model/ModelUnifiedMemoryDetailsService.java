package at.reparierenstattwegwerfen.backoffice.model;

import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdDto;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
public interface ModelUnifiedMemoryDetailsService {

	NamedIdDto getUnifiedMemory(Integer modelUnifiedMemoryId);
}