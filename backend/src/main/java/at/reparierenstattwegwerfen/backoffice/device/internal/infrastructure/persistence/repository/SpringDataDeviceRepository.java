package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode.*;

/**
 * @author Fabian Feichter
 * @since 20.06.2026
 */
public interface SpringDataDeviceRepository extends JpaRepository<DeviceEntity, Integer> {

	List<DeviceEntity> findAllBySellerBusinessPartnerId(Integer sellerBusinessPartnerId);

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

	List<DeviceEntity> findAllByBuyerBusinessPartnerId(Integer buyerBusinessPartnerId);

	@Query("""
		select d.id
		from DeviceEntity d
		where d.status.code = :status
		and d.sellingDate < :soldBefore
		order by d.id
		""")
	List<Integer> findIdsWithStatusSoldBefore(DeviceStatusCode status, LocalDate soldBefore);

	@Query(value = """
		select d
		from DeviceEntity d
		join fetch d.status s
		left join fetch s.deviceStatusClassification
		left join fetch d.grade
		left join fetch d.batteryStatus
		where :includeInactiveDevices = true
		or s.isEndstatus is false
		order by d.id desc
		""", countQuery = """
		select count(d)
		from DeviceEntity d
		join d.status s
		where :includeInactiveDevices = true
		or s.isEndstatus is false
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