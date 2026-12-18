package at.reparierenstattwegwerfen.backoffice.device.internal.domain.status;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 02.07.2026
 */
@Getter
public class DeviceStatusChanged extends AbstractDeviceActivityEvent {

	private final Integer oldStatusId;
	private final Integer newStatusId;

	@Builder
	public DeviceStatusChanged(Actor actor, Integer deviceId, Integer oldStatusId, Integer newStatusId) {
		super(deviceId, actor);
		this.oldStatusId = oldStatusId;
		this.newStatusId = newStatusId;
	}
}