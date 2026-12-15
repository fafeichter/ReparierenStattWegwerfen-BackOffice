package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.creation;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;


/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceCreationUseCase {

	Integer createDevice(CreateNewDeviceCommand command, Actor actor);
}