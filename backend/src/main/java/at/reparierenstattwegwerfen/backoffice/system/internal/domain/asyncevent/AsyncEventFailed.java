package at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainEvent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
@Getter
@Builder
@AllArgsConstructor
public class AsyncEventFailed extends DomainEvent {

	private final UUID id;
	private final String eventType;
	private final Instant publicationDate;
}