package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 16.12.2026
 */
@Value
public class UpdateDeviceSerialNumberRequest {

	String serialNumber;
}