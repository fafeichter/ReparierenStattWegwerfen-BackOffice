package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceSellingAccessoriesUseCase {

	DeviceSellingAccessories getSellingAccessoriesForDevice(Integer deviceId);

	void updateSellingAccessories(Integer deviceId, UpdateDeviceSellingAccessoriesCommand command, UserDetails actor);
}