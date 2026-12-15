package at.reparierenstattwegwerfen.backoffice.device.internal.application.selling;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.DeviceSellingAccessories;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.DeviceSellingAccessoriesUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.UpdateDeviceSellingAccessoriesCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceAccessoriesChanged;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Fabian Feichter
 * @since 08.07.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceSellingAccessoriesService implements DeviceSellingAccessoriesUseCase {

	private final DeviceRepository deviceRepository;
	private final ApplicationEventPublisher events;

	@Transactional(readOnly = true)
	@Override
	public DeviceSellingAccessories getSellingAccessoriesForDevice(Integer deviceId) {
		Device device = deviceRepository.getDeviceById(deviceId);

		return DeviceSellingAccessories.builder()
			.charger(device.getSellingAccessoryCharger())
			.chargingCable(device.getSellingAccessoryChargingCable())
			.originalPackaging(device.getSellingAccessoryOriginalPackaging())
			.build();
	}

	@Transactional
	@Override
	public void updateSellingAccessories(Integer deviceId, UpdateDeviceSellingAccessoriesCommand accessoriesFormDto,
										 UserDetails actor) {
		Device device = deviceRepository.getDeviceById(deviceId);

		boolean accessoriesChanged = device.changeSellingAccessories(accessoriesFormDto.getCharger(),
			accessoriesFormDto.getChargingCable(), accessoriesFormDto.getOriginalPackaging());

		if (accessoriesChanged) {
			deviceRepository.saveDevice(device);

			DeviceAccessoriesChanged deviceAccessoriesChangedEvent = DeviceAccessoriesChanged.builder()
				.source(this)
				.actor(actor)
				.deviceId(deviceId)
				.charger(accessoriesFormDto.getCharger())
				.chargingCable(accessoriesFormDto.getChargingCable())
				.originalPackaging(accessoriesFormDto.getOriginalPackaging())
				.build();
			events.publishEvent(deviceAccessoriesChangedEvent);
		}
	}
}