package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusClassificationCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceStatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusClassificationCode.COMMON;
import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusClassificationCode.RARE;

/**
 * @author Fabian Feichter
 * @since 20.06.2026
 */
@Repository
public interface SpringDataDeviceStatusRepository extends JpaRepository<DeviceStatusEntity, Integer> {

	@Query("""
		from DeviceStatusEntity n
		where n.deviceStatusClassification.code in :classifications
		order by n.sortOrder
		""")
	List<DeviceStatusEntity> findAllByClassificationIn(Collection<DeviceStatusClassificationCode> classifications);

	default List<DeviceStatusEntity> getAllNonSystemStatus() {
		return findAllByClassificationIn(List.of(COMMON, RARE));
	}

	Optional<DeviceStatusEntity> findByCode(DeviceStatusCode code);
}