package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.battery;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;


/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceBatteryHealthUseCase {

	void updateBatteryHealth(Integer deviceId, UpdateBatteryHealthCommand command, Actor actor);
}