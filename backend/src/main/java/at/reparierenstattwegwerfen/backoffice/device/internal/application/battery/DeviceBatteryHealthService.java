package at.reparierenstattwegwerfen.backoffice.device.internal.application.battery;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.DomainEventPublisher;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.battery.DeviceBatteryHealthUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.battery.UpdateBatteryHealthCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Fabian Feichter
 * @since 11.10.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceBatteryHealthService implements DeviceBatteryHealthUseCase {

	private final DeviceRepository deviceRepository;
	private final DeviceBatteryStatusRepository deviceBatteryStatusRepository;
	private final DomainEventPublisher eventPublisher;

	@Transactional
	@Override
	public void updateBatteryHealth(Integer deviceId, UpdateBatteryHealthCommand command, Actor actor) {
		BatteryHealth newBatteryHealth = new BatteryHealth(command.getMaximumCapacity(), command.getCycleCount());
		Device device = deviceRepository.getById(deviceId);

		if (device.isBatteryHealthDifferent(newBatteryHealth)) {
			DeviceBatteryStatus derivedStatus = resolveDerivedStatus(device, newBatteryHealth);
			device.updateBatteryHealth(newBatteryHealth, derivedStatus, actor);

			deviceRepository.save(device);
			eventPublisher.publishEventsOf(device);
		}
	}

	private DeviceBatteryStatus resolveDerivedStatus(Device device, BatteryHealth health) {
		Integer derivedStatusId = health.determineStatusId();
		if (device.isBatteryStatusOutdated(health) && derivedStatusId != null) {
			return deviceBatteryStatusRepository.getById(derivedStatusId);
		}
		return null;
	}
}