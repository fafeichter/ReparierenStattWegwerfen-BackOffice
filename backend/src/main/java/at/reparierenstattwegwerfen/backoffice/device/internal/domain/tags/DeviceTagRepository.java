package at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
public interface DeviceTagRepository {

	DeviceTag getTagById(Integer deviceTagId);

	List<DeviceTag> getAddedTagsForDevice(Integer deviceId);

	List<DeviceTag> getRemainingTagsForDevice(Integer deviceId, Integer modelSeriesId);
}