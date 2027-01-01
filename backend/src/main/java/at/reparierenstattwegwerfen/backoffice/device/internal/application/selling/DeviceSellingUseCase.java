package at.reparierenstattwegwerfen.backoffice.device.internal.application.selling;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;


/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceSellingUseCase {

	DeviceSellingDetails getDeviceSellingDetails(Integer deviceId);

	NamedIdRef getBuyer(Integer deviceId);

	void setSellingDetails(Integer deviceId, SetDeviceSellingDetailsCommand command, Actor actor);
}