package at.reparierenstattwegwerfen.backoffice.device.internal.domain.status;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 14.12.2026
 */
@Getter
public class DeviceArrived extends DeviceStatusChanged {

	public DeviceArrived(Actor actor, Integer deviceId, Integer oldStatusId, Integer newStatusId) {
		super(actor, deviceId, oldStatusId, newStatusId);
	}
}