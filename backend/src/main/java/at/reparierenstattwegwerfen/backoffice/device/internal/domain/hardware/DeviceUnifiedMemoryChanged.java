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
public class DeviceUnifiedMemoryChanged extends AbstractDeviceActivityEvent {

	private final Integer modelUnifiedMemoryId;

	@Builder
	public DeviceUnifiedMemoryChanged(Actor actor, Integer deviceId, Integer modelUnifiedMemoryId) {
		super(deviceId, actor);
		this.modelUnifiedMemoryId = modelUnifiedMemoryId;
	}
}