package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.spareparts;

import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceSparePartsUseCase {

	List<DeviceSparePartItem> load(Integer deviceId);

	List<NamedIdRef> getAvailableSparePartsForDevice(Integer deviceId);

	void addDeviceSparePart(Integer deviceId, AddDeviceSparePartCommand command, UserDetails actor);

	void deleteDeviceSparePart(Integer deviceId, Integer oldDeviceSparePartId, UserDetails actor);
}