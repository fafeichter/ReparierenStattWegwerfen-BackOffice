package at.reparierenstattwegwerfen.backoffice.crossdomainevent;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainEvent;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 20.11.2026
 */
@Getter
public class DeviceBuyerRemoved extends DomainEvent {

	private final Actor actor;
	private final Integer deviceId;
	private final Integer oldBuyerBusinessPartnerId;

	@Builder
	public DeviceBuyerRemoved(Actor actor, Integer deviceId,
											 Integer oldBuyerBusinessPartnerId) {
		this.actor = actor;
		this.deviceId = deviceId;
		this.oldBuyerBusinessPartnerId = oldBuyerBusinessPartnerId;
	}
}