package at.reparierenstattwegwerfen.backoffice.device.internal.domain;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceBaseDetailsDto;
import at.reparierenstattwegwerfen.backoffice.model.*;
import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdDto;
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
public class DeviceBaseDetailsService {

	private final DeviceRepository deviceRepository;
	private final DeviceTagRepository deviceTagRepository;
	private final ModelDetailsService modelDetailsService;
	private final ModelAppleSiliconDetailsService modelAppleSiliconDetailsService;
	private final ModelUnifiedMemoryDetailsService modelUnifiedMemoryDetailsService;
	private final ModelColorDetailsService modelColorDetailsService;
	private final ModelStorageDetailsService modelStorageDetailsService;

	@Transactional(readOnly = true)
	public DeviceBaseDetailsDto getDeviceBaseDetails(Integer deviceId) {
		Device device = deviceRepository.getDeviceById(deviceId);
		Integer deviceModelId = device.getModelId();

		return DeviceBaseDetailsDto.builder()
			.deviceId(deviceId)
			.status(NamedIdDto.from(device.getStatus()))
			.model(modelDetailsService.getModel(deviceModelId))
			.modelNumber(modelDetailsService.getModelNumber(deviceModelId))
			.grade(NamedIdDto.from(device.getGrade()))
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
			.batteryStatus(NamedIdDto.from(device.getBatteryStatus()))
			.tags(deviceTagRepository.getAddedTagsForDevice(deviceId).stream().map(NamedIdDto::from).toList())
			.build();
	}

	@Transactional(readOnly = true)
	public List<Integer> getDeviceIdsWithUrl(String deviceUrl) {
		return deviceRepository.findDeviceIdsByUrl(deviceUrl);
	}
}