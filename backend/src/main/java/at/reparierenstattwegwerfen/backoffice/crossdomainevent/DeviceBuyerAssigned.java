package at.reparierenstattwegwerfen.backoffice.crossdomainevent;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainEvent;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 20.09.2026
 */
@Getter
public class DeviceBuyerAssigned extends DomainEvent {

	private final Actor actor;
	private final Integer deviceId;
	private final Integer buyerBusinessPartnerId;

	@Builder
	public DeviceBuyerAssigned(Actor actor, Integer deviceId,
										   Integer buyerBusinessPartnerId) {
		this.actor = actor;
		this.deviceId = deviceId;
		this.buyerBusinessPartnerId = buyerBusinessPartnerId;
	}
}