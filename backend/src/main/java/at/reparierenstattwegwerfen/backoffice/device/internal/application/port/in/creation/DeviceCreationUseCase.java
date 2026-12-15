package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.creation;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceCreationUseCase {

	Integer createDevice(CreateNewDeviceCommand command, UserDetails actor);
}