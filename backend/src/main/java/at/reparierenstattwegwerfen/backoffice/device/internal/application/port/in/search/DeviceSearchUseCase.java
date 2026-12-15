package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.search;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceSearchUseCase {

	Page<DeviceSummary> search(Pageable page, Boolean includeInactiveDevices);

	List<DeviceOrderedItem> getDevicesOrdered();

	DeviceOrderedItem getDeviceOrdered(Integer deviceId);

	List<DeviceToFinishItem> getDevicesToFinish();

	DeviceToFinishItem getDeviceToFinish(Integer deviceId);

	boolean hasLeftToFinish(Integer oldStatusId, Integer newStatusId);

	List<DeviceOfferedForSaleItem> getDevicesOfferedForSale();

	DeviceOfferedForSaleItem getDeviceOfferedForSale(Integer deviceId);

	List<Integer> findDeviceIdsBySerialNumber(String serialNumber);

	List<Integer> findDeviceIdsByUrl(String url);
}