package at.reparierenstattwegwerfen.backoffice.device.internal.application.details;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.HardwareConfig;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.SerialNumber;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagRepository;
import at.reparierenstattwegwerfen.backoffice.model.*;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.ModelId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
	private final ModelApi modelApi;
	private final ModelAppleSiliconApi modelAppleSiliconApi;
	private final ModelUnifiedMemoryApi modelUnifiedMemoryApi;
	private final ModelColorApi modelColorApi;
	private final ModelStorageApi modelStorageApi;

	@Transactional(readOnly = true)
	@Override
	public DeviceBaseDetails getDeviceBaseDetails(Integer deviceId) {
		Device device = deviceRepository.getById(DeviceId.of(deviceId));
		ModelId deviceModelId = device.getModelId();
		HardwareConfig hardware = device.getHardwareConfig();
		BatteryHealth batteryHealth = device.getBatteryHealth();

		return DeviceBaseDetails.builder()
			.deviceId(deviceId)
			.status(NamedIdRef.from(device.getStatus()))
			.model(modelApi.getModel(deviceModelId))
			.modelNumber(modelApi.getModelNumber(deviceModelId))
			.grade(NamedIdRef.from(device.getGrade()))
			.technicalSpecsUrl(modelApi.getTechnicalSpecsUrl(deviceModelId))
			.appleSilicon(Optional.ofNullable(hardware.getAppleSiliconId())
				.map(modelAppleSiliconApi::getAppleSilicon)
				.orElse(null))
			.unifiedMemory(Optional.ofNullable(hardware.getAppleSiliconUnifiedMemoryId())
				.map(modelUnifiedMemoryApi::getUnifiedMemory)
				.orElse(null))
			.storage(Optional.ofNullable(hardware.getStorageId())
				.map(modelStorageApi::getStorage)
				.orElse(null))
			.color(Optional.ofNullable(hardware.getColorId())
				.map(modelColorApi::getColor)
				.orElse(null))
			.serialNumber(SerialNumber.valueOrNull(device.getSerialNumber()))
			.batteryMaximumCapacity(batteryHealth.getMaximumCapacity())
			.batteryCycleCount(batteryHealth.getCycleCount())
			.batteryStatus(NamedIdRef.from(device.getBatteryStatus()))
			.tags(deviceTagRepository.findAllAddedToDevice(device.getDeviceId()).stream().map(NamedIdRef::from).toList())
			.build();
	}
}