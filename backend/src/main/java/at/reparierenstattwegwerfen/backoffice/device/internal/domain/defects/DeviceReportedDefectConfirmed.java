package at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 13.10.2026
 */
@Getter
public class DeviceReportedDefectConfirmed extends AbstractDeviceActivityEvent {

	private final String reportedDefect;

	@Builder
	public DeviceReportedDefectConfirmed(Actor actor, Integer deviceId, String reportedDefect) {
		super(deviceId, actor);
		this.reportedDefect = reportedDefect;
	}
}