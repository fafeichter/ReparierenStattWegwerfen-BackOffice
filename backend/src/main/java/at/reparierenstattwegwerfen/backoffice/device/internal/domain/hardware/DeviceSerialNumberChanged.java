package at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 20.09.2026
 */
@Getter
public class DeviceSerialNumberChanged extends AbstractDeviceActivityEvent {

	private final String serialNumber;

	@Builder
	public DeviceSerialNumberChanged(Actor actor, Integer deviceId, String serialNumber) {
		super(deviceId, actor);
		this.serialNumber = serialNumber;
	}
}