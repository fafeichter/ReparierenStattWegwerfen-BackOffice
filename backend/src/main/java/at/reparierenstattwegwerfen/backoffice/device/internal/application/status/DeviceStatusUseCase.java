package at.reparierenstattwegwerfen.backoffice.device.internal.application.status;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceStatusUseCase {

	List<NamedIdRef> getAllNonSystemStatus();

	NamedIdRef getStatus(Integer deviceId);

	void updateStatusOfDevice(Integer deviceId, Integer newStatusId, Actor actor);
}