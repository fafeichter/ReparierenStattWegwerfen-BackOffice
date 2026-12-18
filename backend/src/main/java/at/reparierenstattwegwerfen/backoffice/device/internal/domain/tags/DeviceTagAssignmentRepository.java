package at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceTagAssignmentRepository {

	void save(DeviceTagAssignment assignment);

	void deleteByDeviceIdAndTagId(DeviceId deviceId, Integer tagId);
}