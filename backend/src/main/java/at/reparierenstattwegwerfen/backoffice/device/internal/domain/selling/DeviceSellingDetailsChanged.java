package at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 14.12.2026
 */
@Getter
public class DeviceSellingDetailsChanged extends AbstractDeviceActivityEvent {

	@Builder
	public DeviceSellingDetailsChanged(Actor actor, Integer deviceId) {
		super(deviceId, actor);
	}
}