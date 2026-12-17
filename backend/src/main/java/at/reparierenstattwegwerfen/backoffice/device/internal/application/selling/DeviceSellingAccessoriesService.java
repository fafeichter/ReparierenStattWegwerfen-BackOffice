package at.reparierenstattwegwerfen.backoffice.device.internal.application.selling;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.SellingAccessories;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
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
	public DeviceSellingAccessoriesDetails getSellingAccessoriesForDevice(Integer deviceId) {
		SellingAccessories accessories = deviceRepository.getById(DeviceId.of(deviceId)).getSellingAccessories();

		return DeviceSellingAccessoriesDetails.builder()
			.charger(accessories.getCharger())
			.chargingCable(accessories.getChargingCable())
			.originalPackaging(accessories.getOriginalPackaging())
			.build();
	}

	@Transactional
	@Override
	public void updateSellingAccessories(Integer deviceId, UpdateDeviceSellingAccessoriesCommand command, Actor actor) {
		Device device = deviceRepository.getById(DeviceId.of(deviceId));

		SellingAccessories newAccessories = new SellingAccessories(command.getCharger(), command.getChargingCable(),
			command.getOriginalPackaging());

		if (device.changeSellingAccessories(newAccessories, actor)) {
			deviceRepository.save(device);
			eventPublisher.publishEventsOf(device);
		}
	}
}