package at.reparierenstattwegwerfen.backoffice.model;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;

/**
 * @author Fabian Feichter
 * @since 25.10.2026
 */
public interface ModelStorageApi {

	NamedIdRef getStorage(Integer modelStorageId);
}