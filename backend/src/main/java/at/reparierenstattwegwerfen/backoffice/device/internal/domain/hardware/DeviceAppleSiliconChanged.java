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
public class DeviceAppleSiliconChanged extends AbstractDeviceActivityEvent {

	private final Integer modelAppleSiliconId;

	@Builder
	public DeviceAppleSiliconChanged(Actor actor, Integer deviceId, Integer modelAppleSiliconId) {
		super(deviceId, actor);
		this.modelAppleSiliconId = modelAppleSiliconId;
	}
}