package at.reparierenstattwegwerfen.backoffice.device.internal.application.hardware;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.HardwareConfig;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.SerialNumber;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Fabian Feichter
 * @since 13.10.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceHardwareService implements DeviceHardwareUseCase {

	private final DeviceRepository deviceRepository;
	private final DomainEventPublisher eventPublisher;

	@Transactional
	@Override
	public void updateSerialNumber(Integer deviceId, String newSerialNumber, Actor actor) {
		Device device = deviceRepository.getById(DeviceId.of(deviceId));

		if (device.changeSerialNumber(SerialNumber.ofNullable(newSerialNumber), actor)) {
			deviceRepository.save(device);
			eventPublisher.publishEventsOf(device);
		}
	}

	@Transactional
	@Override
	public void updateHardwareConfigOfDevice(Integer deviceId, UpdateHardwareConfigCommand command, Actor actor) {
		Device device = deviceRepository.getById(DeviceId.of(deviceId));

		HardwareConfig newHardwareConfig = new HardwareConfig(
			command.getModelAppleSiliconId(),
			command.getModelAppleSiliconUnifiedMemoryId(),
			command.getModelStorageId(),
			command.getModelColorId()
		);

		if (device.changeHardware(newHardwareConfig, actor)) {
			deviceRepository.save(device);
			eventPublisher.publishEventsOf(device);
		}
	}
}