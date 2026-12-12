package at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
public interface DeviceInstalledSparePartRepository {

	DeviceInstalledSparePart getInstalledSparePartById(Integer installedSparePartId);

	DeviceInstalledSparePart saveInstalledSparePart(DeviceInstalledSparePart sparePart);

	void deleteInstalledSparePartById(Integer installedSparePartId);

	List<DeviceInstalledSparePart> getInstalledSparePartsForDevice(Integer deviceId);
}