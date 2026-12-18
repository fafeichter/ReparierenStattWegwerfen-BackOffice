package at.reparierenstattwegwerfen.backoffice.device.internal.domain.status;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 02.07.2026
 */
@Getter
public class DeviceCreated extends DeviceStatusChanged {

	public DeviceCreated(Actor actor, Integer deviceId, Integer oldStatusId, Integer newStatusId) {
		super(actor, deviceId, oldStatusId, newStatusId);
	}
}