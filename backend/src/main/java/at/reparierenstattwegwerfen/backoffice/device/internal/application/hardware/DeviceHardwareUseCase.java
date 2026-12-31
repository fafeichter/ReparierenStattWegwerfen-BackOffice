package at.reparierenstattwegwerfen.backoffice.device.internal.application.hardware;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;


/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceHardwareUseCase {

	NamedIdRef getAppleSilicon(Integer deviceId);

	NamedIdRef getUnifiedMemory(Integer deviceId);

	NamedIdRef getStorage(Integer deviceId);

	NamedIdRef getColor(Integer deviceId);

	String getSerialNumber(Integer deviceId);

	void updateSerialNumber(Integer deviceId, String newSerialNumber, Actor actor);

	void updateHardwareConfigOfDevice(Integer deviceId, UpdateHardwareConfigCommand command, Actor actor);
}