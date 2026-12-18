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
public class DeviceTagAdded extends AbstractDeviceActivityEvent {

	private final Integer newDeviceTagId;

	@Builder
	public DeviceTagAdded(Actor actor, Integer deviceId, Integer newDeviceTagId) {
		super(deviceId, actor);
		this.newDeviceTagId = newDeviceTagId;
	}
}