package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.status;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceStatusUseCase {

	List<NamedIdRef> getAllNonSystemStatus();

	void updateStatusOfDevice(Integer deviceId, Integer newStatusId, Actor actor);
}