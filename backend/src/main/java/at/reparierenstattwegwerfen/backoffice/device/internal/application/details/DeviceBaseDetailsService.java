package at.reparierenstattwegwerfen.backoffice.device.internal.application.details;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.details.DeviceBaseDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.details.DeviceBaseDetailsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagRepository;
import at.reparierenstattwegwerfen.backoffice.model.*;
import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceBaseDetailsService implements DeviceBaseDetailsUseCase {

	private final DeviceRepository deviceRepository;
	private final DeviceTagRepository deviceTagRepository;
	private final ModelDetailsService modelDetailsService;
	private final ModelAppleSiliconDetailsService modelAppleSiliconDetailsService;
	private final ModelUnifiedMemoryDetailsService modelUnifiedMemoryDetailsService;
	private final ModelColorDetailsService modelColorDetailsService;
	private final ModelStorageDetailsService modelStorageDetailsService;

	@Transactional(readOnly = true)
	@Override
	public DeviceBaseDetails getDeviceBaseDetails(Integer deviceId) {
		Device device = deviceRepository.getDeviceById(deviceId);
		Integer deviceModelId = device.getModelId();

		return DeviceBaseDetails.builder()
			.deviceId(deviceId)
			.status(NamedIdRef.from(device.getStatus()))
			.model(modelDetailsService.getModel(deviceModelId))
			.modelNumber(modelDetailsService.getModelNumber(deviceModelId))
			.grade(NamedIdRef.from(device.getGrade()))
			.technicalSpecsUrl(modelDetailsService.getTechnicalSpecsUrl(deviceModelId))
			.appleSilicon(Optional.ofNullable(device.getModelAppleSiliconId())
				.map(modelAppleSiliconDetailsService::getAppleSilicon)
				.orElse(null))
			.unifiedMemory(Optional.ofNullable(device.getModelAppleSiliconUnifiedMemoryId())
				.map(modelUnifiedMemoryDetailsService::getUnifiedMemory)
				.orElse(null))
			.storage(Optional.ofNullable(device.getModelStorageId())
				.map(modelStorageDetailsService::getStorage)
				.orElse(null))
			.color(Optional.ofNullable(device.getModelColorId())
				.map(modelColorDetailsService::getColor)
				.orElse(null))
			.serialNumber(device.getSerialNumber())
			.batteryMaximumCapacity(device.getBatteryMaximumCapacity())
			.batteryCycleCount(device.getBatteryCycleCount())
			.batteryStatus(NamedIdRef.from(device.getBatteryStatus()))
			.tags(deviceTagRepository.getAddedTagsForDevice(deviceId).stream().map(NamedIdRef::from).toList())
			.build();
	}

	@Transactional(readOnly = true)
	@Override
	public List<Integer> getDeviceIdsWithUrl(String deviceUrl) {
		return deviceRepository.findDeviceIdsByUrl(deviceUrl);
	}
}