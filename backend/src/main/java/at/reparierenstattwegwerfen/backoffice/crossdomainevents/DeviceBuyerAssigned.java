package at.reparierenstattwegwerfen.backoffice.crossdomainevents;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainEvent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 20.09.2026
 */
@Getter
@Builder
@AllArgsConstructor
public class DeviceBuyerAssigned extends DomainEvent {

	private final Actor actor;
	private final Integer deviceId;
	private final Integer buyerBusinessPartnerId;
}