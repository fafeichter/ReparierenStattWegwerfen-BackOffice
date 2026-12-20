package at.reparierenstattwegwerfen.backoffice.system.internal.application.asyncevent;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
public interface FailedAsyncEventUseCase {

	List<FailedAsyncEventDetails> getFailedAsyncEvents();
}