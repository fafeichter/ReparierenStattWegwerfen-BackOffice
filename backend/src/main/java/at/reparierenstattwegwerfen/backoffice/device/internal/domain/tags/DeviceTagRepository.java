package at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
public interface DeviceTagRepository {

	DeviceTag getById(Integer deviceTagId);

	List<DeviceTag> findAllAddedToDevice(Integer deviceId);

	List<DeviceTag> findAllRemainingForDevice(Integer deviceId, Integer modelSeriesId);
}