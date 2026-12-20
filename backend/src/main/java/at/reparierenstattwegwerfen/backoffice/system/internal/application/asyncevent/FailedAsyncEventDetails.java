package at.reparierenstattwegwerfen.backoffice.system.internal.application.asyncevent;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.UUID;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
@Value
@Builder
public class FailedAsyncEventDetails {
	UUID id;
	String eventType;
	Instant publicationDate;
}