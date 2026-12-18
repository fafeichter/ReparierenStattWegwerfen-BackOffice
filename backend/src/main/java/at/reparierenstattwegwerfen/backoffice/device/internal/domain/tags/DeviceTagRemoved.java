package at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 02.07.2026
 */
@Getter
public class DeviceTagRemoved extends AbstractDeviceActivityEvent {

	private final Integer oldDeviceTagId;

	@Builder
	public DeviceTagRemoved(Actor actor, Integer deviceId, Integer oldDeviceTagId) {
		super(deviceId, actor);
		this.oldDeviceTagId = oldDeviceTagId;
	}
}