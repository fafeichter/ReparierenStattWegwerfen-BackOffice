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
public class DeviceReportedDefectNotConfirmed extends AbstractDeviceActivityEvent {

	private final String reportedDefect;
	private final String correctedDefect;

	@Builder
	public DeviceReportedDefectNotConfirmed(Actor actor, Integer deviceId, String reportedDefect,
											String correctedDefect) {
		super(deviceId, actor);
		this.reportedDefect = reportedDefect;
		this.correctedDefect = correctedDefect;
	}
}