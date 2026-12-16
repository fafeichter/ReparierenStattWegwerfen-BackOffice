package at.reparierenstattwegwerfen.backoffice.device.internal.domain.status;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 14.12.2026
 */
@Getter
public class DeviceInRepair extends DeviceStatusChanged {

	public DeviceInRepair(Actor actor, Integer deviceId, Integer oldStatusId, Integer newStatusId) {
		super(actor, deviceId, oldStatusId, newStatusId);
	}
}