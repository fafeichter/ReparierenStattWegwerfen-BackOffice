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
public class DeviceStorageChanged extends AbstractDeviceActivityEvent {

	private final Integer modelStorageId;

	@Builder
	public DeviceStorageChanged(Actor actor, Integer deviceId, Integer modelStorageId) {
		super(deviceId, actor);
		this.modelStorageId = modelStorageId;
	}
}