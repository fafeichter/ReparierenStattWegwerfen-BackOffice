package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.defects;

import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class DeviceDefectsView {
	String reportedDefect;
	Boolean reportedDefectConfirmed;
	String correctedDefect;
}