package at.reparierenstattwegwerfen.backoffice.device.internal.application.hardware;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.hardware.DeviceHardwareUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.hardware.UpdateHardwareConfigCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.HardwareChange;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Fabian Feichter
 * @since 13.10.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceHardwareService implements DeviceHardwareUseCase {

	private final DeviceRepository deviceRepository;
	private final ApplicationEventPublisher events;

	@Transactional
	@Override
	public void updateSerialNumber(Integer deviceId, String newSerialNumber, UserDetails actor) {
		Device device = deviceRepository.getDeviceById(deviceId);

		if (device.changeSerialNumber(newSerialNumber)) {
			deviceRepository.saveDevice(device);

			DeviceSerialNumberChanged serialNumberChangedEvent = DeviceSerialNumberChanged.builder()
				.source(this)
				.actor(actor)
				.deviceId(deviceId)
				.serialNumber(newSerialNumber)
				.build();
			events.publishEvent(serialNumberChangedEvent);
		}
	}


	@Transactional
	@Override
	public void updateHardwareConfigOfDevice(Integer deviceId, UpdateHardwareConfigCommand updateHardwareConfigDto, UserDetails actor) {
		Device device = deviceRepository.getDeviceById(deviceId);

		Integer newModelAppleSiliconId = updateHardwareConfigDto.getModelAppleSiliconId();
		Integer newModelAppleSiliconUnifiedMemoryId = updateHardwareConfigDto.getModelAppleSiliconUnifiedMemoryId();
		Integer newModelStorageId = updateHardwareConfigDto.getModelStorageId();
		Integer newModelColorId = updateHardwareConfigDto.getModelColorId();

		HardwareChange change = device.changeHardware(newModelAppleSiliconId, newModelAppleSiliconUnifiedMemoryId,
			newModelStorageId, newModelColorId);
		boolean updateModelAppleSilicon = change.isAppleSiliconChanged();
		boolean updateModelAppleSiliconUnifiedMemory = change.isUnifiedMemoryChanged();
		boolean updateModelStorage = change.isStorageChanged();
		boolean updateModelColor = change.isColorChanged();

		if (change.isAnyChanged()) {
			deviceRepository.saveDevice(device);

			List<AbstractDeviceActivityEvent> deviceEvents = new ArrayList<>();
			if (updateModelAppleSilicon) {
				DeviceAppleSiliconChanged appleSiliconChanged = DeviceAppleSiliconChanged.builder()
					.source(this)
					.actor(actor)
					.deviceId(deviceId)
					.modelAppleSiliconId(newModelAppleSiliconId)
					.build();
				deviceEvents.add(appleSiliconChanged);
			}

			if (updateModelAppleSiliconUnifiedMemory) {
				DeviceUnifiedMemoryChanged unifiedMemoryChangedEvent = DeviceUnifiedMemoryChanged.builder()
					.source(this)
					.actor(actor)
					.deviceId(deviceId)
					.modelUnifiedMemoryId(newModelAppleSiliconUnifiedMemoryId)
					.build();
				deviceEvents.add(unifiedMemoryChangedEvent);
			}

			if (updateModelStorage) {
				DeviceStorageChanged storageChangedEvent = DeviceStorageChanged.builder()
					.source(this)
					.actor(actor)
					.deviceId(deviceId)
					.modelStorageId(newModelStorageId)
					.build();
				deviceEvents.add(storageChangedEvent);
			}

			if (updateModelColor) {
				DeviceColorChanged deviceColorChangedEvent = DeviceColorChanged.builder()
					.source(this)
					.actor(actor)
					.deviceId(deviceId)
					.modelColorId(newModelColorId)
					.build();
				deviceEvents.add(deviceColorChangedEvent);
			}

			deviceEvents.forEach(events::publishEvent);
		}
	}
}