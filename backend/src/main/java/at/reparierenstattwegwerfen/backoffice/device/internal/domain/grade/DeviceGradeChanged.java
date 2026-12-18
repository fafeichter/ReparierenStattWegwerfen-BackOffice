package at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 02.07.2026
 */
@Getter
public class DeviceGradeChanged extends AbstractDeviceActivityEvent {

	private final Integer newGradeId;

	@Builder
	public DeviceGradeChanged(Actor actor, Integer deviceId, Integer newGradeId) {
		super(deviceId, actor);
		this.newGradeId = newGradeId;
	}
}