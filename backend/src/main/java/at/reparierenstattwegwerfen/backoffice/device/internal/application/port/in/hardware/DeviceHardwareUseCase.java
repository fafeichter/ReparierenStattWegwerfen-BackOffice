package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.hardware;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;


/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceHardwareUseCase {

	void updateSerialNumber(Integer deviceId, String newSerialNumber, Actor actor);

	void updateHardwareConfigOfDevice(Integer deviceId, UpdateHardwareConfigCommand command, Actor actor);
}