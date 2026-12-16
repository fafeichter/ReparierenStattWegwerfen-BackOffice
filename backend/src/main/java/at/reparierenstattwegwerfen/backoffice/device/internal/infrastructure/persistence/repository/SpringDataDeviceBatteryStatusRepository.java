package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceBatteryStatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * @author Fabian Feichter
 * @since 20.06.2026
 */
@Repository
public interface SpringDataDeviceBatteryStatusRepository extends JpaRepository<DeviceBatteryStatusEntity, Integer> {

	@Query("""
		from DeviceBatteryStatusEntity n
		order by n.sortOrder asc
		""")
	List<DeviceBatteryStatusEntity> getAllBatteryStatus();

	Optional<DeviceBatteryStatusEntity> findByCode(DeviceBatteryStatusCode code);
}