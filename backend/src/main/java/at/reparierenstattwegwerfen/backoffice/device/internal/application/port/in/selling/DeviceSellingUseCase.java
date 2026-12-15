package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;


/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceSellingUseCase {

	DeviceSellingView getDeviceSellingDetails(Integer deviceId);

	void setSellingDetails(Integer deviceId, SetDeviceSellingDetailsCommand command, Actor actor);
}