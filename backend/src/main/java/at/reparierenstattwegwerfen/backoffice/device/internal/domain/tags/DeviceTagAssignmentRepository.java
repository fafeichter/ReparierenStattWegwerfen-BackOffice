package at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceTagAssignmentRepository {

	void save(DeviceTagAssignment assignment);

	void deleteByDeviceIdAndTagId(Integer deviceId, Integer tagId);
}