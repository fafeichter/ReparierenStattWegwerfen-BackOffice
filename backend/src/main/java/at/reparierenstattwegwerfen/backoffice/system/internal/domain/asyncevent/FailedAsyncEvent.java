package at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent;

import lombok.Builder;
import lombok.NonNull;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
@Value
@Builder
public class FailedAsyncEvent {

	@NonNull
	UUID id;

	@NonNull
	String listenerId;

	@NonNull
	String eventType;

	@NonNull
	String serializedEvent;

	@NonNull
	Instant publicationDate;

	Instant completionDate;

	@NonNull
	String status;

	int completionAttempts;

	Instant lastResubmissionDate;
}