package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.battery;

import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceBatteryStatusUseCase {

	List<NamedIdRef> getAllStatus();

	void updateBatteryStatus(Integer deviceId, Integer newBatteryStatusId, UserDetails actor);
}