package at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
public interface DeviceTagRepository {

	DeviceTag getById(Integer deviceTagId);

	List<DeviceTag> findAllAddedToDevice(DeviceId deviceId);

	List<DeviceTag> findAllRemainingForDevice(DeviceId deviceId, Integer modelSeriesId);
}