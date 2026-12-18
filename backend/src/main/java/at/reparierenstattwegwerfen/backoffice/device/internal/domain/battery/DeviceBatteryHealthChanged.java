package at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 20.09.2026
 */
@Getter
public class DeviceBatteryHealthChanged extends AbstractDeviceActivityEvent {

	private final Integer maximumCapacity;
	private final Integer cycleCount;

	@Builder
	public DeviceBatteryHealthChanged(Actor actor, Integer deviceId, Integer maximumCapacity,
									  Integer cycleCount) {
		super(deviceId, actor);
		this.maximumCapacity = maximumCapacity;
		this.cycleCount = cycleCount;
	}
}