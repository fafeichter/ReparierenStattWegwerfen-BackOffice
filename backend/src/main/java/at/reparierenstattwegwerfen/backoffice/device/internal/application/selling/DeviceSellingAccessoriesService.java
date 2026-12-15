package at.reparierenstattwegwerfen.backoffice.device.internal.application.selling;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.DomainEventPublisher;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.DeviceSellingAccessoriesUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.DeviceSellingAccessoriesView;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.UpdateDeviceSellingAccessoriesCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.SellingAccessories;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.RequiredArgsConstructor;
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
	private final DomainEventPublisher eventPublisher;

	@Transactional(readOnly = true)
	@Override
	public DeviceSellingAccessoriesView getSellingAccessoriesForDevice(Integer deviceId) {
		Device device = deviceRepository.getById(deviceId);

		return DeviceSellingAccessoriesView.builder()
			.charger(device.getSellingAccessoryCharger())
			.chargingCable(device.getSellingAccessoryChargingCable())
			.originalPackaging(device.getSellingAccessoryOriginalPackaging())
			.build();
	}

	@Transactional
	@Override
	public void updateSellingAccessories(Integer deviceId, UpdateDeviceSellingAccessoriesCommand command, Actor actor) {
		Device device = deviceRepository.getById(deviceId);

		SellingAccessories newAccessories = new SellingAccessories(command.getCharger(), command.getChargingCable(),
			command.getOriginalPackaging());

		if (device.changeSellingAccessories(newAccessories, actor)) {
			deviceRepository.save(device);
			eventPublisher.publishEventsOf(device);
		}
	}
}