package at.reparierenstattwegwerfen.backoffice.device.internal.domain.status;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 28.10.2026
 */
@Getter
public class DeviceSold extends DeviceStatusChanged {

	public DeviceSold(Actor actor, Integer deviceId, Integer oldStatusId, Integer newStatusId) {
		super(actor, deviceId, oldStatusId, newStatusId);
	}
}