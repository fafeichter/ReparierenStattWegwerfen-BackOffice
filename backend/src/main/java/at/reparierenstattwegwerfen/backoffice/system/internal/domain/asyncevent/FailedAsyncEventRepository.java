package at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
public interface FailedAsyncEventRepository {

	List<FailedAsyncEvent> findAll();
}