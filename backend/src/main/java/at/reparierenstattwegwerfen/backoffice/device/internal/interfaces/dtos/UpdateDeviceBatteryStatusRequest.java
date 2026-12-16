package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 16.12.2026
 */
@Value
public class UpdateDeviceBatteryStatusRequest {

	@NotNull
	Integer batteryStatusId;

	@JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
	public UpdateDeviceBatteryStatusRequest(Integer batteryStatusId) {
		this.batteryStatusId = batteryStatusId;
	}
}