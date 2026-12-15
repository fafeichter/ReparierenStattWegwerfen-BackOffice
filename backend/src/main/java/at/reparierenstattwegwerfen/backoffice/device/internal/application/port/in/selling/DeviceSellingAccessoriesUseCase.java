package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;


/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceSellingAccessoriesUseCase {

	DeviceSellingAccessoriesView getSellingAccessoriesForDevice(Integer deviceId);

	void updateSellingAccessories(Integer deviceId, UpdateDeviceSellingAccessoriesCommand command, Actor actor);
}