package at.reparierenstattwegwerfen.backoffice.model;

import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
public interface ModelColorDetailsService {

	NamedIdRef getColor(Integer modelColorId);
}