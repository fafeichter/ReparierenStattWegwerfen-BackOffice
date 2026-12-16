package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityTypeCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceActivityTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @author Fabian Feichter
 * @since 20.06.2026
 */
@Repository
public interface SpringDataDeviceActivityTypeRepository extends JpaRepository<DeviceActivityTypeEntity, Integer> {

	Optional<DeviceActivityTypeEntity> findByCode(DeviceActivityTypeCode code);
}