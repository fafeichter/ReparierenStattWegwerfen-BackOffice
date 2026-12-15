package at.reparierenstattwegwerfen.backoffice.device.internal.application.battery;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.battery.DeviceBatteryHealthUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.battery.UpdateBatteryHealthCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.BatteryHealth;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryHealthChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.SystemUser;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UserDetails;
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
	private final ApplicationEventPublisher events;

	@Transactional
	@Override
	public void updateBatteryHealth(Integer deviceId, UpdateBatteryHealthCommand command, UserDetails actor) {
		BatteryHealth newDeviceBaseBattery = new BatteryHealth(command.getMaximumCapacity(), command.getCycleCount());

		Device device = deviceRepository.getDeviceById(deviceId);

		if (device.changeBatteryHealth(newDeviceBaseBattery)) {
			boolean batteryStatusAutomaticallySetOrUpdated = device.isBatteryStatusOutdated(newDeviceBaseBattery);

			if (batteryStatusAutomaticallySetOrUpdated) {
				device.setBatteryStatus(newDeviceBaseBattery.determineStatusId() != null ?
					deviceBatteryStatusRepository.getBatteryStatusById(newDeviceBaseBattery.determineStatusId()) : null);
			}

			deviceRepository.saveDevice(device);

			DeviceBatteryHealthChanged batteryHealthChangedEvent = DeviceBatteryHealthChanged.builder()
				.source(this)
				.actor(actor)
				.deviceId(deviceId)
				.maximumCapacity(newDeviceBaseBattery.getMaximumCapacity())
				.cycleCount(newDeviceBaseBattery.getCycleCount())
				.build();
			events.publishEvent(batteryHealthChangedEvent);

			if (batteryStatusAutomaticallySetOrUpdated) {
				DeviceBatteryStatusChanged deviceBatteryStatusChangedEvent = DeviceBatteryStatusChanged.builder()
					.source(this)
					.actor(SystemUser.get())
					.deviceId(deviceId)
					.newBatteryStatusId(newDeviceBaseBattery.determineStatusId())
					.build();
				events.publishEvent(deviceBatteryStatusChangedEvent);
			}
		}
	}
}