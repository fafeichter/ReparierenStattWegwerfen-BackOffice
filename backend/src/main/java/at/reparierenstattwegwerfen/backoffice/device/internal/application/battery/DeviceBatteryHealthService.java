package at.reparierenstattwegwerfen.backoffice.device.internal.application.battery;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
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

	@Transactional(readOnly = true)
	@Override
	public DeviceBatteryHealthDetails getBatteryHealth(Integer deviceId) {
		BatteryHealth batteryHealth = deviceRepository.getBatteryHealth(DeviceId.of(deviceId));

		return DeviceBatteryHealthDetails.builder()
			.maximumCapacity(batteryHealth.getMaximumCapacity())
			.cycleCount(batteryHealth.getCycleCount())
			.build();
	}

	@Transactional
	@Override
	public void updateBatteryHealth(Integer deviceId, UpdateBatteryHealthCommand command, Actor actor) {
		BatteryHealth newBatteryHealth = new BatteryHealth(command.getMaximumCapacity(), command.getCycleCount());
		Device device = deviceRepository.getById(DeviceId.of(deviceId));

		if (device.isBatteryHealthDifferent(newBatteryHealth)) {
			DeviceBatteryStatus derivedStatus = resolveDerivedStatus(device, newBatteryHealth);
			device.updateBatteryHealth(newBatteryHealth, derivedStatus, actor);

			deviceRepository.save(device);
			eventPublisher.publishEventsOf(device);
		}
	}

	private DeviceBatteryStatus resolveDerivedStatus(Device device, BatteryHealth health) {
		DeviceBatteryStatusCode derivedStatusCode = health.determineStatusCode();

		if (device.isBatteryStatusOutdated(health) && derivedStatusCode != null) {
			return deviceBatteryStatusRepository.getByCode(derivedStatusCode);
		}

		return null;
	}
}