package at.reparierenstattwegwerfen.backoffice.device.internal.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
public interface DeviceRepository {

	Device getDeviceById(Integer deviceId);

	Device saveDevice(Device device);

	List<Device> getDeviceBySellerBusinessPartnerId(Integer sellerBusinessPartnerId);

	List<Device> getDevicesOrdered();

	List<Device> getDevicesToFinish();

	List<Device> getDevicesOfferedForSale();

	List<Device> getByBuyerBusinessPartnerId(Integer buyerBusinessPartnerId);

	void archiveSoldDevices(List<Integer> deviceIds);

	List<Integer> findDevicesToArchive();

	Page<Device> search(Pageable page, Boolean includeInactiveDevices);

	List<Integer> findDeviceIdsBySerialNumber(String serialNumber);

	List<Integer> findDeviceIdsByUrl(String deviceUrl);
}