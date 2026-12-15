package at.reparierenstattwegwerfen.backoffice.device.internal.domain.status;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 14.12.2026
 */
@Getter
public class DeviceOfferedForSale extends DeviceStatusChanged {

	public DeviceOfferedForSale(Actor actor, Integer deviceId, Integer oldStatusId) {
		super(actor, deviceId, oldStatusId, DeviceStatus.ID_OFFERED_FOR_SALE);
	}
}