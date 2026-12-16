package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceInstalledSparePartEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Repository
public interface SpringDataDeviceInstalledSparePartRepository extends JpaRepository<DeviceInstalledSparePartEntity, Integer> {

	@Query("""
		from DeviceInstalledSparePartEntity sp
		where sp.deviceId = :deviceId
		order by sp.date
		""")
	List<DeviceInstalledSparePartEntity> getSparePartsForDevice(Integer deviceId);

	@Query("""
		from DeviceInstalledSparePartEntity sp
		where sp.deviceId in :deviceIds
		order by sp.date
		""")
	List<DeviceInstalledSparePartEntity> getSparePartsForDevices(Collection<Integer> deviceIds);
}