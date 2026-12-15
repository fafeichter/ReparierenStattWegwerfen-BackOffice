package at.reparierenstattwegwerfen.backoffice.device.internal.application.battery;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.battery.DeviceBatteryStatusUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusRepository;
import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * @author Fabian Feichter
 * @since 07.07.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceBatteryStatusService implements DeviceBatteryStatusUseCase {

	private final DeviceRepository deviceRepository;
	private final DeviceBatteryStatusRepository deviceBatteryStatusRepository;
	private final ApplicationEventPublisher events;

	@Transactional(readOnly = true)
	@Override
	public List<NamedIdRef> getAllStatus() {
		return deviceBatteryStatusRepository.getAllBatteryStatus()
			.stream()
			.map(NamedIdRef::from)
			.toList();
	}

	@Transactional
	@Override
	public void updateBatteryStatus(Integer deviceId, Integer newBatteryStatusId, UserDetails actor) {
		Device device = deviceRepository.getDeviceById(deviceId);

		if (!Objects.equals(device.getBatteryStatusId(), newBatteryStatusId)) {
			device.setBatteryStatus(deviceBatteryStatusRepository.getBatteryStatusById(newBatteryStatusId));
			deviceRepository.saveDevice(device);

			DeviceBatteryStatusChanged deviceBatteryStatusChangedEvent = DeviceBatteryStatusChanged.builder()
				.source(this).actor(actor)
				.deviceId(deviceId)
				.newBatteryStatusId(newBatteryStatusId)
				.build();
			events.publishEvent(deviceBatteryStatusChangedEvent);
		}
	}
}