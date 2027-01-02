package at.reparierenstattwegwerfen.backoffice.device.internal.application.search;

import at.reparierenstattwegwerfen.backoffice.databasemetrics.LogDatabaseMetrics;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.earnings.DeviceEarning;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePart;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePartRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusClassification;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode.CREATED;
import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode.OFFERED_FOR_SALE;

/**
 * @author Fabian Feichter
 * @since 22.09.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceSearchService implements DeviceSearchUseCase {

	private final DeviceRepository deviceRepository;
	private final DeviceModelLookup modelLookup;
	private final DeviceActivityRepository deviceActivityRepository;
	private final DeviceInstalledSparePartRepository deviceInstalledSparePartRepository;
	private final DeviceStatusRepository deviceStatusRepository;

	@Transactional(readOnly = true)
	@Override
	public PageResult<DeviceSummary> search(PageQuery page, Boolean includeInactiveDevices) {
		PageResult<Device> devices = deviceRepository.search(page, includeInactiveDevices);
		List<DeviceId> deviceIds = devices.getContent().stream().map(Device::getDeviceId).toList();
		Map<DeviceId, List<DeviceInstalledSparePart>> sparePartsByDevice = deviceInstalledSparePartRepository
			.findAllByDeviceIds(deviceIds);
		Map<DeviceId, LocalDateTime> lastActivityByDevice = deviceActivityRepository
			.findLastActivityDates(deviceIds);

		return devices
			.map(device -> {
				List<DeviceInstalledSparePart> spareParts = sparePartsByDevice
					.getOrDefault(device.getDeviceId(), List.of());
				DeviceEarning deviceEarning = new DeviceEarning(device, spareParts);

				return DeviceSummary.builder()
					.deviceId(device.getId())
					.status(NamedIdRef.from(device.getStatus()))
					.model(modelLookup.model(device))
					.appleSilicon(modelLookup.appleSilicon(device))
					.unifiedMemory(modelLookup.unifiedMemory(device))
					.storage(modelLookup.storage(device))
					.earning(Money.amountOrNull(deviceEarning.getEarning()))
					.lastActivity(lastActivityByDevice.get(device.getDeviceId()))
					.build();
			});
	}

	@LogDatabaseMetrics
	@Transactional(readOnly = true)
	@Override
	public DeviceListSummary<DeviceOrderedSummary> getDevicesOrdered() {
		return toListSummary(deviceRepository.findAllOrdered(), this::toOrderedSummary);
	}

	@Transactional(readOnly = true)
	@Override
	public BigDecimal getTotalCostOfDevicesOrdered() {
		return calculateTotalCost(deviceRepository.findAllOrdered());
	}

	@Transactional(readOnly = true)
	@Override
	public boolean isDeviceOrdered(Integer deviceId) {
		return hasStatusCode(deviceRepository.getStatusId(DeviceId.of(deviceId)), CREATED);
	}

	@Transactional(readOnly = true)
	@Override
	public DeviceOrderedSummary getDeviceOrdered(Integer deviceId) {
		return toOrderedSummary(deviceRepository.getById(DeviceId.of(deviceId)));
	}

	private DeviceOrderedSummary toOrderedSummary(Device device) {
		return DeviceOrderedSummary.builder()
			.deviceId(device.getId())
			.statusDate(device.getStatusDate())
			.buyingDate(device.getBuyingDate())
			.model(modelLookup.model(device))
			.appleSilicon(modelLookup.appleSilicon(device))
			.unifiedMemory(modelLookup.unifiedMemory(device))
			.storage(modelLookup.storage(device))
			.build();
	}

	@LogDatabaseMetrics
	@Transactional(readOnly = true)
	@Override
	public DeviceListSummary<DeviceToFinishSummary> getDevicesToFinish() {
		return toListSummary(deviceRepository.findAllToFinish(), this::toToFinishSummary);
	}

	@Transactional(readOnly = true)
	@Override
	public BigDecimal getTotalCostOfDevicesToFinish() {
		return calculateTotalCost(deviceRepository.findAllToFinish());
	}

	@Transactional(readOnly = true)
	@Override
	public boolean isDeviceToFinish(Integer deviceId) {
		return isToFinish(deviceRepository.getStatusId(DeviceId.of(deviceId)));
	}

	@Transactional(readOnly = true)
	@Override
	public DeviceToFinishSummary getDeviceToFinish(Integer deviceId) {
		return toToFinishSummary(deviceRepository.getById(DeviceId.of(deviceId)));
	}

	@Transactional(readOnly = true)
	@Override
	public boolean isNoLongerToFinish(Integer oldStatusId, Integer newStatusId) {
		return isToFinish(oldStatusId) && !isToFinish(newStatusId);
	}

	@Transactional(readOnly = true)
	@Override
	public boolean isNoLongerOrdered(Integer oldStatusId, Integer newStatusId) {
		return hasStatusCode(oldStatusId, CREATED) && !hasStatusCode(newStatusId, CREATED);
	}

	@Transactional(readOnly = true)
	@Override
	public boolean isNoLongerOfferedForSale(Integer oldStatusId, Integer newStatusId) {
		return hasStatusCode(oldStatusId, OFFERED_FOR_SALE) && !hasStatusCode(newStatusId, OFFERED_FOR_SALE);
	}

	private boolean isToFinish(Integer statusId) {
		return statusId != null && deviceStatusRepository.getById(statusId).isToFinish();
	}

	private boolean hasStatusCode(Integer statusId, DeviceStatusCode code) {
		return statusId != null && deviceStatusRepository.getById(statusId).getCode() == code;
	}

	private DeviceToFinishSummary toToFinishSummary(Device device) {
		return DeviceToFinishSummary.builder()
			.deviceId(device.getId())
			.status(toStatus(device.getStatus()))
			.statusDate(device.getStatusDate())
			.model(modelLookup.model(device))
			.appleSilicon(modelLookup.appleSilicon(device))
			.unifiedMemory(modelLookup.unifiedMemory(device))
			.storage(modelLookup.storage(device))
			.build();
	}

	private DeviceToFinishSummary.Status toStatus(DeviceStatus status) {
		if (status == null) {
			return null;
		}

		DeviceStatusClassification classification = status.getDeviceStatusClassification();

		return DeviceToFinishSummary.Status.builder()
			.id(status.getId())
			.name(status.getName())
			.endstatus(status.getIsEndstatus())
			.sortOrder(status.getSortOrder())
			.classification(classification != null
				? DeviceToFinishSummary.StatusClassification.builder()
				.id(classification.getId())
				.name(classification.getName())
				.build()
				: null)
			.build();
	}

	@LogDatabaseMetrics
	@Transactional(readOnly = true)
	@Override
	public DeviceListSummary<DeviceOfferedForSaleSummary> getDevicesOfferedForSale() {
		return toListSummary(deviceRepository.findAllOfferedForSale(), this::toOfferedForSaleSummary);
	}

	@Transactional(readOnly = true)
	@Override
	public BigDecimal getTotalCostOfDevicesOfferedForSale() {
		return calculateTotalCost(deviceRepository.findAllOfferedForSale());
	}

	@Transactional(readOnly = true)
	@Override
	public boolean isDeviceOfferedForSale(Integer deviceId) {
		return hasStatusCode(deviceRepository.getStatusId(DeviceId.of(deviceId)), OFFERED_FOR_SALE);
	}

	@Transactional(readOnly = true)
	@Override
	public DeviceOfferedForSaleSummary getDeviceOfferedForSale(Integer deviceId) {
		return toOfferedForSaleSummary(deviceRepository.getById(DeviceId.of(deviceId)));
	}

	private DeviceOfferedForSaleSummary toOfferedForSaleSummary(Device device) {
		return DeviceOfferedForSaleSummary.builder()
			.deviceId(device.getId())
			.statusDate(device.getStatusDate().toLocalDate())
			.model(modelLookup.model(device))
			.appleSilicon(modelLookup.appleSilicon(device))
			.unifiedMemory(modelLookup.unifiedMemory(device))
			.storage(modelLookup.storage(device))
			.build();
	}

	@Transactional(readOnly = true)
	@Override
	public List<Integer> findDeviceIdsBySerialNumber(String serialNumber) {
		return deviceRepository.findIdsBySerialNumber(serialNumber).stream().map(DeviceId::value).toList();
	}

	@Transactional(readOnly = true)
	@Override
	public List<Integer> findDeviceIdsByUrl(String url) {
		return deviceRepository.findIdsByUrl(url).stream().map(DeviceId::value).toList();
	}

	private <T> DeviceListSummary<T> toListSummary(List<Device> devices, Function<Device, T> toSummary) {
		return new DeviceListSummary<>(calculateTotalCost(devices), devices.stream().map(toSummary).toList());
	}

	private BigDecimal calculateTotalCost(List<Device> devices) {
		Map<DeviceId, List<DeviceInstalledSparePart>> sparePartsByDevice = deviceInstalledSparePartRepository
			.findAllByDeviceIds(devices.stream().map(Device::getDeviceId).toList());

		return devices.stream()
			.map(device -> new DeviceEarning(device, sparePartsByDevice.getOrDefault(device.getDeviceId(), List.of())))
			.map(DeviceEarning::getTotalCost)
			.reduce(Money.ZERO, Money::add)
			.getAmount();
	}
}