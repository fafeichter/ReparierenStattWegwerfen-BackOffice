package at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
public interface DeviceInstalledSparePartRepository {

	DeviceInstalledSparePart getById(Integer installedSparePartId);

	DeviceInstalledSparePart save(DeviceInstalledSparePart sparePart);

	void deleteById(Integer installedSparePartId);

	List<DeviceInstalledSparePart> findAllByDeviceId(Integer deviceId);

	Map<Integer, List<DeviceInstalledSparePart>> findAllByDeviceIds(Collection<Integer> deviceIds);
}