package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceTagAssignmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * @author Fabian Feichter
 * @since 20.06.2026
 */
public interface SpringDataDeviceTagAssignmentRepository extends JpaRepository<DeviceTagAssignmentEntity, Integer> {

	void deleteByDeviceIdAndDeviceTagId(Integer deviceId, Integer deviceTagId);
}