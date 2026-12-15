package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceGradeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 20.06.2026
 */
@Repository
public interface SpringDataDeviceGradeRepository extends JpaRepository<DeviceGradeEntity, Integer> {

	@Query("""
		from DeviceGradeEntity g
		order by g.sortOrder
		""")
	List<DeviceGradeEntity> getAllDeviceGrades();
}