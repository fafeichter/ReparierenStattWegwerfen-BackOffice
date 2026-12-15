package at.reparierenstattwegwerfen.backoffice.device.internal.application.details;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.details.DeviceBaseView;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.details.DeviceBaseDetailsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagRepository;
import at.reparierenstattwegwerfen.backoffice.model.*;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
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
	private final ModelApi modelApi;
	private final ModelAppleSiliconApi modelAppleSiliconApi;
	private final ModelUnifiedMemoryApi modelUnifiedMemoryApi;
	private final ModelColorApi modelColorApi;
	private final ModelStorageApi modelStorageApi;

	@Transactional(readOnly = true)
	@Override
	public DeviceBaseView getDeviceBaseDetails(Integer deviceId) {
		Device device = deviceRepository.getById(deviceId);
		Integer deviceModelId = device.getModelId();

		return DeviceBaseView.builder()
			.deviceId(deviceId)
			.status(NamedIdRef.from(device.getStatus()))
			.model(modelApi.getModel(deviceModelId))
			.modelNumber(modelApi.getModelNumber(deviceModelId))
			.grade(NamedIdRef.from(device.getGrade()))
			.technicalSpecsUrl(modelApi.getTechnicalSpecsUrl(deviceModelId))
			.appleSilicon(Optional.ofNullable(device.getModelAppleSiliconId())
				.map(modelAppleSiliconApi::getAppleSilicon)
				.orElse(null))
			.unifiedMemory(Optional.ofNullable(device.getModelAppleSiliconUnifiedMemoryId())
				.map(modelUnifiedMemoryApi::getUnifiedMemory)
				.orElse(null))
			.storage(Optional.ofNullable(device.getModelStorageId())
				.map(modelStorageApi::getStorage)
				.orElse(null))
			.color(Optional.ofNullable(device.getModelColorId())
				.map(modelColorApi::getColor)
				.orElse(null))
			.serialNumber(device.getSerialNumber())
			.batteryMaximumCapacity(device.getBatteryMaximumCapacity())
			.batteryCycleCount(device.getBatteryCycleCount())
			.batteryStatus(NamedIdRef.from(device.getBatteryStatus()))
			.tags(deviceTagRepository.findAllAddedToDevice(deviceId).stream().map(NamedIdRef::from).toList())
			.build();
	}

	@Transactional(readOnly = true)
	@Override
	public List<Integer> getDeviceIdsWithUrl(String deviceUrl) {
		return deviceRepository.findIdsByUrl(deviceUrl);
	}
}