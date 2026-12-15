package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.battery;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceBatteryHealthUseCase {

	void updateBatteryHealth(Integer deviceId, UpdateBatteryHealthCommand command, UserDetails actor);
}