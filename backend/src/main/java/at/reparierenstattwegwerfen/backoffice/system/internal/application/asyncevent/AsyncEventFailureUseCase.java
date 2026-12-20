package at.reparierenstattwegwerfen.backoffice.system.internal.application.asyncevent;

import java.time.Instant;
import java.util.UUID;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
public interface AsyncEventFailureUseCase {

	boolean failIfRetryLimitReached(UUID id, String eventType, Instant publicationDate, int completionAttempts);
}