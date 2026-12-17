package at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 20.09.2026
 */
@Getter
public class DeviceCorrectedDefectChanged extends AbstractDeviceActivityEvent {

	private final String correctedDefect;

	@Builder
	public DeviceCorrectedDefectChanged(Actor actor, Integer deviceId, String correctedDefect) {
		super(deviceId, actor);
		this.correctedDefect = correctedDefect;
	}
}