package at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 07.07.2026
 */
@Getter
public class DeviceBatteryStatusChanged extends AbstractDeviceActivityEvent {

	private final Integer newBatteryStatusId;

	@Builder
	public DeviceBatteryStatusChanged(Actor actor, Integer deviceId, Integer newBatteryStatusId) {
		super(deviceId, actor);
		this.newBatteryStatusId = newBatteryStatusId;
	}
}