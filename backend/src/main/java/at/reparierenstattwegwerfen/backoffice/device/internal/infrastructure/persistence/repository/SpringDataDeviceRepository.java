package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceEntity;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode.ARRIVED;
import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode.CREATED;
import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode.IN_REPAIR;
import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode.OFFERED_FOR_SALE;
import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode.REPAIRED;
import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode.SOLD;

/**
 * @author Fabian Feichter
 * @since 20.06.2026
 */
@Repository
public interface SpringDataDeviceRepository extends JpaRepository<DeviceEntity, Integer> {

	List<DeviceEntity> getDeviceBySellerBusinessPartnerId(Integer sellerBusinessPartnerId);

	@Query("""
		select d
		from DeviceEntity d
		join fetch d.status s
		left join fetch s.deviceStatusClassification
		left join fetch d.grade
		left join fetch d.batteryStatus
		where s.code in :statusCodes
		order by s.sortOrder, d.statusDate, d.id
		""")
	List<DeviceEntity> findAllWithStatusIn(Collection<DeviceStatusCode> statusCodes);

	default List<DeviceEntity> getDevicesOrdered() {
		return findAllWithStatusIn(List.of(CREATED));
	}

	default List<DeviceEntity> getDevicesToFinish() {
		return findAllWithStatusIn(List.of(ARRIVED, IN_REPAIR, REPAIRED));
	}

	default List<DeviceEntity> getDevicesOfferedForSale() {
		return findAllWithStatusIn(List.of(OFFERED_FOR_SALE));
	}

	List<DeviceEntity> getByBuyerBusinessPartnerId(Integer sellerBusinessPartnerId);

	@Query("""
		from DeviceEntity d
		where d.status.code = :soldStatus
		and d.sellingDate < current_date - 365 day
		""")
	List<DeviceEntity> findDevicesSoldBeforeOneYear(DeviceStatusCode soldStatus);

	default List<DeviceEntity> findDevicesToArchive() {
		return findDevicesSoldBeforeOneYear(SOLD);
	}

	@Query("""
		from DeviceEntity d
		where :includeInactiveDevices = true
		or d.status.id in (
			select s.id
			from DeviceStatusEntity s
			where s.isEndstatus is false
		)
		order by d.id desc
		""")
	Page<DeviceEntity> search(Pageable page, Boolean includeInactiveDevices);

	@Query("""
		select d.id
		from DeviceEntity d
		where d.serialNumber like concat('%', :serialNumber, '%')
		""")
	List<Integer> findDeviceIdsBySerialNumber(String serialNumber);

	@Query("""
		select d.id
		from DeviceEntity d
		where d.url = :url
		""")
	List<Integer> findDeviceIdsByUrl(String url);
}