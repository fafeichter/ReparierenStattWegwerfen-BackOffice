package at.reparierenstattwegwerfen.backoffice.device.internal.application.search;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageResult;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceSearchUseCase {

	PageResult<DeviceSummary> search(PageQuery page, Boolean includeInactiveDevices);

	DeviceListSummary<DeviceOrderedSummary> getDevicesOrdered();

	BigDecimal getTotalCostOfDevicesOrdered();

	boolean isDeviceOrdered(Integer deviceId);

	DeviceOrderedSummary getDeviceOrdered(Integer deviceId);

	DeviceListSummary<DeviceToFinishSummary> getDevicesToFinish();

	BigDecimal getTotalCostOfDevicesToFinish();

	boolean isDeviceToFinish(Integer deviceId);

	DeviceToFinishSummary getDeviceToFinish(Integer deviceId);

	boolean isNoLongerToFinish(Integer oldStatusId, Integer newStatusId);

	boolean isNoLongerOrdered(Integer oldStatusId, Integer newStatusId);

	boolean isNoLongerOfferedForSale(Integer oldStatusId, Integer newStatusId);

	DeviceListSummary<DeviceOfferedForSaleSummary> getDevicesOfferedForSale();

	BigDecimal getTotalCostOfDevicesOfferedForSale();

	boolean isDeviceOfferedForSale(Integer deviceId);

	DeviceOfferedForSaleSummary getDeviceOfferedForSale(Integer deviceId);

	List<Integer> findDeviceIdsBySerialNumber(String serialNumber);

	List<Integer> findDeviceIdsByUrl(String url);
}