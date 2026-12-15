package at.reparierenstattwegwerfen.backoffice.device.internal.application.search;

import at.reparierenstattwegwerfen.backoffice.databasemetrics.LogDatabaseMetrics;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.activity.DeviceActivityService;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.search.*;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.earnings.DeviceEarning;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePart;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePartRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusClassification;
import at.reparierenstattwegwerfen.backoffice.model.ModelAppleSiliconDetailsService;
import at.reparierenstattwegwerfen.backoffice.model.ModelDetailsService;
import at.reparierenstattwegwerfen.backoffice.model.ModelStorageDetailsService;
import at.reparierenstattwegwerfen.backoffice.model.ModelUnifiedMemoryDetailsService;
import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * @author Fabian Feichter
 * @since 22.09.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceSearchService implements DeviceSearchUseCase {

	private final DeviceRepository deviceRepository;
	private final ModelDetailsService modelDetailsService;
	private final ModelAppleSiliconDetailsService modelAppleSiliconDetailsService;
	private final ModelUnifiedMemoryDetailsService modelUnifiedMemoryDetailsService;
	private final ModelStorageDetailsService modelStorageDetailsService;
	private final DeviceActivityService deviceActivityService;
	private final DeviceInstalledSparePartRepository deviceInstalledSparePartRepository;

	@Transactional(readOnly = true)
	@Override
	public Page<DeviceSummary> search(Pageable page, Boolean includeInactiveDevices) {
		return deviceRepository.search(page, includeInactiveDevices)
			.map(device -> {
				List<DeviceInstalledSparePart> spareParts = deviceInstalledSparePartRepository
					.getInstalledSparePartsForDevice(device.getId());
				DeviceEarning deviceEarning = new DeviceEarning(device, spareParts);

				return DeviceSummary.builder()
					.deviceId(device.getId())
					.status(NamedIdRef.from(device.getStatus()))
					.model(modelDetailsService.getModel(device.getModelId()))
					.appleSilicon(Optional.ofNullable(device.getModelAppleSiliconId())
						.map(modelAppleSiliconDetailsService::getAppleSilicon)
						.orElse(null))
					.unifiedMemory(Optional.ofNullable(device.getModelAppleSiliconUnifiedMemoryId())
						.map(modelUnifiedMemoryDetailsService::getUnifiedMemory)
						.orElse(null))
					.storage(Optional.ofNullable(device.getModelStorageId())
						.map(modelStorageDetailsService::getStorage)
						.orElse(null))
					.earning(deviceEarning.getEarning())
					.lastActivity(deviceActivityService.getLastActivityDateForDevice(device.getId()))
					.build();
			});
	}

	@LogDatabaseMetrics
	@Transactional(readOnly = true)
	@Override
	public List<DeviceOrderedItem> getDevicesOrdered() {
		return deviceRepository.getDevicesOrdered()
			.stream()
			.map(this::toOrderedItem)
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public DeviceOrderedItem getDeviceOrdered(Integer deviceId) {
		return toOrderedItem(deviceRepository.getDeviceById(deviceId));
	}

	private DeviceOrderedItem toOrderedItem(Device device) {
		return DeviceOrderedItem.builder()
			.deviceId(device.getId())
			.statusDate(device.getStatusDate())
			.buyingDate(device.getBuyingDate())
			.model(modelDetailsService.getModel(device.getModelId()))
			.appleSilicon(Optional.ofNullable(device.getModelAppleSiliconId())
				.map(modelAppleSiliconDetailsService::getAppleSilicon)
				.orElse(null))
			.unifiedMemory(Optional.ofNullable(device.getModelAppleSiliconUnifiedMemoryId())
				.map(modelUnifiedMemoryDetailsService::getUnifiedMemory)
				.orElse(null))
			.storage(Optional.ofNullable(device.getModelStorageId())
				.map(modelStorageDetailsService::getStorage)
				.orElse(null))
			.build();
	}

	@LogDatabaseMetrics
	@Transactional(readOnly = true)
	@Override
	public List<DeviceToFinishItem> getDevicesToFinish() {
		return deviceRepository.getDevicesToFinish()
			.stream()
			.map(this::toToFinishItem)
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public DeviceToFinishItem getDeviceToFinish(Integer deviceId) {
		return toToFinishItem(deviceRepository.getDeviceById(deviceId));
	}

	@Override
	public boolean hasLeftToFinish(Integer oldStatusId, Integer newStatusId) {
		Set<Integer> toFinishStatusIds = DeviceStatus.getToFinishStatusIds();

		return oldStatusId != null && toFinishStatusIds.contains(oldStatusId) &&
			!toFinishStatusIds.contains(newStatusId);
	}

	private DeviceToFinishItem toToFinishItem(Device device) {
		return DeviceToFinishItem.builder()
			.deviceId(device.getId())
			.status(toStatus(device.getStatus()))
			.statusDate(device.getStatusDate())
			.model(modelDetailsService.getModel(device.getModelId()))
			.appleSilicon(Optional.ofNullable(device.getModelAppleSiliconId())
				.map(modelAppleSiliconDetailsService::getAppleSilicon)
				.orElse(null))
			.unifiedMemory(Optional.ofNullable(device.getModelAppleSiliconUnifiedMemoryId())
				.map(modelUnifiedMemoryDetailsService::getUnifiedMemory)
				.orElse(null))
			.storage(Optional.ofNullable(device.getModelStorageId())
				.map(modelStorageDetailsService::getStorage)
				.orElse(null))
			.build();
	}

	private DeviceToFinishItem.Status toStatus(DeviceStatus status) {
		if (status == null) {
			return null;
		}

		DeviceStatusClassification classification = status.getDeviceStatusClassification();

		return DeviceToFinishItem.Status.builder()
			.id(status.getId())
			.name(status.getName())
			.endstatus(status.getIsEndstatus())
			.sortOrder(status.getSortOrder())
			.classification(classification != null
				? DeviceToFinishItem.StatusClassification.builder()
					.id(classification.getId())
					.name(classification.getName())
					.build()
				: null)
			.build();
	}

	@LogDatabaseMetrics
	@Transactional(readOnly = true)
	@Override
	public List<DeviceOfferedForSaleItem> getDevicesOfferedForSale() {
		return deviceRepository.getDevicesOfferedForSale()
			.stream()
			.map(this::toOfferedForSaleItem)
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public DeviceOfferedForSaleItem getDeviceOfferedForSale(Integer deviceId) {
		return toOfferedForSaleItem(deviceRepository.getDeviceById(deviceId));
	}

	private DeviceOfferedForSaleItem toOfferedForSaleItem(Device device) {
		return DeviceOfferedForSaleItem.builder()
			.deviceId(device.getId())
			.statusDate(device.getStatusDate().toLocalDate())
			.model(modelDetailsService.getModel(device.getModelId()))
			.appleSilicon(Optional.ofNullable(device.getModelAppleSiliconId())
				.map(modelAppleSiliconDetailsService::getAppleSilicon)
				.orElse(null))
			.unifiedMemory(Optional.ofNullable(device.getModelAppleSiliconUnifiedMemoryId())
				.map(modelUnifiedMemoryDetailsService::getUnifiedMemory)
				.orElse(null))
			.storage(Optional.ofNullable(device.getModelStorageId())
				.map(modelStorageDetailsService::getStorage)
				.orElse(null))
			.build();
	}

	@Transactional(readOnly = true)
	@Override
	public List<Integer> findDeviceIdsBySerialNumber(String serialNumber) {
		return deviceRepository.findDeviceIdsBySerialNumber(serialNumber);
	}

	@Transactional(readOnly = true)
	@Override
	public List<Integer> findDeviceIdsByUrl(String url) {
		return deviceRepository.findDeviceIdsByUrl(url);
	}
}