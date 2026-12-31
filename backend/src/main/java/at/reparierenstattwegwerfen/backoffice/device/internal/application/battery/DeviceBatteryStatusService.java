package at.reparierenstattwegwerfen.backoffice.device.internal.application.battery;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * @author Fabian Feichter
 * @since 07.07.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceBatteryStatusService implements DeviceBatteryStatusUseCase {

	private final DeviceRepository deviceRepository;
	private final DeviceBatteryStatusRepository deviceBatteryStatusRepository;
	private final DomainEventPublisher eventPublisher;

	@Transactional(readOnly = true)
	@Override
	public List<NamedIdRef> getAllStatus() {
		return deviceBatteryStatusRepository.findAll()
			.stream()
			.map(NamedIdRef::from)
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public NamedIdRef getBatteryStatus(Integer deviceId) {
		return Optional.ofNullable(deviceRepository.getBatteryStatusId(DeviceId.of(deviceId)))
			.map(deviceBatteryStatusRepository::getById)
			.map(NamedIdRef::from)
			.orElse(null);
	}

	@Transactional
	@Override
	public void updateBatteryStatus(Integer deviceId, Integer newBatteryStatusId, Actor actor) {
		Device device = deviceRepository.getById(DeviceId.of(deviceId));

		if (!device.hasBatteryStatus(newBatteryStatusId)) {
			DeviceBatteryStatus newBatteryStatus = deviceBatteryStatusRepository.getById(newBatteryStatusId);
			device.changeBatteryStatus(newBatteryStatus, actor);

			deviceRepository.save(device);
			eventPublisher.publishEventsOf(device);
		}
	}
}