package at.reparierenstattwegwerfen.backoffice.device.internal.application.battery;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;


/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceBatteryHealthUseCase {

	DeviceBatteryHealthDetails getBatteryHealth(Integer deviceId);

	void updateBatteryHealth(Integer deviceId, UpdateBatteryHealthCommand command, Actor actor);
}