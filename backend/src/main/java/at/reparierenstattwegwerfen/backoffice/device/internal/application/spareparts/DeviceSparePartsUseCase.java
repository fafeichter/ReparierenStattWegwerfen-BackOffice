package at.reparierenstattwegwerfen.backoffice.device.internal.application.spareparts;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceSparePartsUseCase {

	List<DeviceSparePartSummary> load(Integer deviceId);

	DeviceSparePartSummary getDeviceSparePart(Integer deviceSparePartId);

	List<NamedIdRef> getAvailableSparePartsForDevice(Integer deviceId);

	void addDeviceSparePart(Integer deviceId, AddDeviceSparePartCommand command, Actor actor);

	void deleteDeviceSparePart(Integer deviceId, Integer oldDeviceSparePartId, Actor actor);
}