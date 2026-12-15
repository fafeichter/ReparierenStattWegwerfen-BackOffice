package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.hardware;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceHardwareUseCase {

	void updateSerialNumber(Integer deviceId, String newSerialNumber, UserDetails actor);

	void updateHardwareConfigOfDevice(Integer deviceId, UpdateHardwareConfigCommand command, UserDetails actor);
}