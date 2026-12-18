package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import jakarta.validation.constraints.NotEmpty;
import lombok.Builder;
import lombok.Data;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Data
@Builder
public class DeviceDefectsDetailsResponse {

	@NotEmpty
	private final String reportedDefect;

	private final Boolean reportedDefectConfirmed;

	private final String correctedDefect;
}