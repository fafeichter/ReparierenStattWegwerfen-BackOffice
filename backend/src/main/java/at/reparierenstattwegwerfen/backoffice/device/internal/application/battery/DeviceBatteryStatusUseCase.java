package at.reparierenstattwegwerfen.backoffice.device.internal.application.battery;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceBatteryStatusUseCase {

	List<NamedIdRef> getAllStatus();

	NamedIdRef getBatteryStatus(Integer deviceId);

	void updateBatteryStatus(Integer deviceId, Integer newBatteryStatusId, Actor actor);
}