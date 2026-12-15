package at.reparierenstattwegwerfen.backoffice.device.internal.domain;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageResult;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
public interface DeviceRepository {

	Device getById(Integer deviceId);

	Device save(Device device);

	List<Device> findAllBySeller(Integer sellerBusinessPartnerId);

	List<Device> findAllByBuyer(Integer buyerBusinessPartnerId);

	List<Device> findAllOrdered();

	List<Device> findAllToFinish();

	List<Device> findAllOfferedForSale();

	List<Device> findAllToArchive();

	PageResult<Device> search(PageQuery page, Boolean includeInactiveDevices);

	List<Integer> findIdsBySerialNumber(String serialNumber);

	List<Integer> findIdsByUrl(String deviceUrl);
}