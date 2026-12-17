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
public class DeviceColorChanged extends AbstractDeviceActivityEvent {

	private final Integer modelColorId;

	@Builder
	public DeviceColorChanged(Actor actor, Integer deviceId, Integer modelColorId) {
		super(deviceId, actor);
		this.modelColorId = modelColorId;
	}
}