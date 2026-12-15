package at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
public interface DeviceInstalledSparePartRepository {

	DeviceInstalledSparePart getById(Integer installedSparePartId);

	DeviceInstalledSparePart save(DeviceInstalledSparePart sparePart);

	void deleteById(Integer installedSparePartId);

	List<DeviceInstalledSparePart> findAllByDeviceId(Integer deviceId);
}