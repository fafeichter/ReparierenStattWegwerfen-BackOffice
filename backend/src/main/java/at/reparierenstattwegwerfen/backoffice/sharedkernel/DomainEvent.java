package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import lombok.Getter;

import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
public abstract class DomainEvent {

	private final LocalDateTime occurredAt;

	protected DomainEvent() {
		this.occurredAt = LocalDateTime.now();
	}
}