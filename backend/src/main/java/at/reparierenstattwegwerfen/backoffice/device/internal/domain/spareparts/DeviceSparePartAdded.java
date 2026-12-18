package at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 25.09.2026
 */
@Getter
public class DeviceSparePartAdded extends AbstractDeviceActivityEvent {

	private final Integer deviceSparePartId;

	@Builder
	public DeviceSparePartAdded(Actor actor, Integer deviceId, Integer deviceSparePartId) {
		super(deviceId, actor);
		this.deviceSparePartId = deviceSparePartId;
	}
}