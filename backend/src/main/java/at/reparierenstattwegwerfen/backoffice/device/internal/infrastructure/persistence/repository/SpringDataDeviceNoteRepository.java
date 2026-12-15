package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceNoteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Repository
public interface SpringDataDeviceNoteRepository extends JpaRepository<DeviceNoteEntity, Integer> {

	@Query("""
		from DeviceNoteEntity n
		where n.deviceId = :deviceId
		order by n.date desc
		""")
	List<DeviceNoteEntity> getDeviceNotesForDevice(Integer deviceId);
}