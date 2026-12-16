package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 16.12.2026
 */
@Value
public class UpdateDeviceSerialNumberRequest {

	String serialNumber;

	@JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
	public UpdateDeviceSerialNumberRequest(String serialNumber) {
		this.serialNumber = serialNumber;
	}
}