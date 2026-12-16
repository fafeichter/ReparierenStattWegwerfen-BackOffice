package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceTagAssignmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * @author Fabian Feichter
 * @since 20.06.2026
 */
@Repository
public interface SpringDataDeviceTagAssignmentRepository extends JpaRepository<DeviceTagAssignmentEntity, Integer> {

	void deleteByDeviceIdAndDeviceTagId(Integer deviceId, Integer deviceTagId);
}