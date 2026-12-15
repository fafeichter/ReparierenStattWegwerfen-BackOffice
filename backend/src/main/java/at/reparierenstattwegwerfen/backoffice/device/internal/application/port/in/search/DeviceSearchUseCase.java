package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.search;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageResult;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceSearchUseCase {

	PageResult<DeviceSummary> search(PageQuery page, Boolean includeInactiveDevices);

	List<DeviceOrderedSummary> getDevicesOrdered();

	DeviceOrderedSummary getDeviceOrdered(Integer deviceId);

	List<DeviceToFinishSummary> getDevicesToFinish();

	DeviceToFinishSummary getDeviceToFinish(Integer deviceId);

	boolean hasLeftToFinish(Integer oldStatusId, Integer newStatusId);

	boolean hasLeftOrdered(Integer oldStatusId);

	boolean hasLeftOfferedForSale(Integer oldStatusId);

	List<DeviceOfferedForSaleSummary> getDevicesOfferedForSale();

	DeviceOfferedForSaleSummary getDeviceOfferedForSale(Integer deviceId);

	List<Integer> findDeviceIdsBySerialNumber(String serialNumber);

	List<Integer> findDeviceIdsByUrl(String url);
}