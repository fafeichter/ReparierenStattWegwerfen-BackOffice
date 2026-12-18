package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import jakarta.validation.constraints.Size;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 16.12.2026
 */
@Value
public class UpdateDeviceSerialNumberRequest {

	@Size(max = 12)
	String serialNumber;
}