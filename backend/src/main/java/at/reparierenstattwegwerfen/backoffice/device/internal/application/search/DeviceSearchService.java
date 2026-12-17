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
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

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
		List<Integer> deviceIds = devices.getContent().stream().map(Device::getId).toList();
		Map<Integer, List<DeviceInstalledSparePart>> sparePartsByDevice = deviceInstalledSparePartRepository
			.findAllByDeviceIds(deviceIds);
		Map<Integer, LocalDateTime> lastActivityByDevice = deviceActivityRepository
			.findLastActivityDates(deviceIds);

		return devices
			.map(device -> {
				List<DeviceInstalledSparePart> spareParts = sparePartsByDevice
					.getOrDefault(device.getId(), List.of());
				DeviceEarning deviceEarning = new DeviceEarning(device, spareParts);

				return DeviceSummary.builder()
					.deviceId(device.getId())
					.status(NamedIdRef.from(device.getStatus()))
					.model(modelLookup.model(device))
					.appleSilicon(modelLookup.appleSilicon(device))
					.unifiedMemory(modelLookup.unifiedMemory(device))
					.storage(modelLookup.storage(device))
					.earning(Money.amountOrNull(deviceEarning.getEarning()))
					.lastActivity(lastActivityByDevice.get(device.getId()))
					.build();
			});
	}

	@LogDatabaseMetrics
	@Transactional(readOnly = true)
	@Override
	public List<DeviceOrderedSummary> getDevicesOrdered() {
		return deviceRepository.findAllOrdered()
			.stream()
			.map(this::toOrderedSummary)
			.toList();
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
	public List<DeviceToFinishSummary> getDevicesToFinish() {
		return deviceRepository.findAllToFinish()
			.stream()
			.map(this::toToFinishSummary)
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public DeviceToFinishSummary getDeviceToFinish(Integer deviceId) {
		return toToFinishSummary(deviceRepository.getById(DeviceId.of(deviceId)));
	}

	@Transactional(readOnly = true)
	@Override
	public boolean hasLeftToFinish(Integer oldStatusId, Integer newStatusId) {
		return isToFinish(oldStatusId) && !isToFinish(newStatusId);
	}

	@Transactional(readOnly = true)
	@Override
	public boolean hasLeftOrdered(Integer oldStatusId) {
		return hasStatusCode(oldStatusId, CREATED);
	}

	@Transactional(readOnly = true)
	@Override
	public boolean hasLeftOfferedForSale(Integer oldStatusId) {
		return hasStatusCode(oldStatusId, OFFERED_FOR_SALE);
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
	public List<DeviceOfferedForSaleSummary> getDevicesOfferedForSale() {
		return deviceRepository.findAllOfferedForSale()
			.stream()
			.map(this::toOfferedForSaleSummary)
			.toList();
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
		return deviceRepository.findIdsBySerialNumber(serialNumber);
	}

	@Transactional(readOnly = true)
	@Override
	public List<Integer> findDeviceIdsByUrl(String url) {
		return deviceRepository.findIdsByUrl(url);
	}
}