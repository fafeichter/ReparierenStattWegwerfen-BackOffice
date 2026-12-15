package at.reparierenstattwegwerfen.backoffice.crossdomainevent;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainEvent;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 21.09.2026
 */
@Getter
public class DeviceSellerAssigned extends DomainEvent {

	private final Actor actor;
	private final Integer deviceId;
	private final Integer sellerBusinessPartnerId;

	@Builder
	public DeviceSellerAssigned(Actor actor, Integer deviceId,
											Integer sellerBusinessPartnerId) {
		this.actor = actor;
		this.deviceId = deviceId;
		this.sellerBusinessPartnerId = sellerBusinessPartnerId;
	}
}