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
public class DeviceReportedDefectChanged extends AbstractDeviceActivityEvent {

	private final String reportedDefect;

	@Builder
	public DeviceReportedDefectChanged(Actor actor, Integer deviceId, String reportedDefect) {
		super(deviceId, actor);
		this.reportedDefect = reportedDefect;
	}
}