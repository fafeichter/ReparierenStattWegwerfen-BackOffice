package at.reparierenstattwegwerfen.backoffice.device.internal.application.selling;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerLookupApi;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.DomainEventPublisher;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.DeviceSellingUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.DeviceSellingView;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.SetDeviceSellingDetailsCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceSellingService implements DeviceSellingUseCase {

	private final DeviceRepository deviceRepository;
	private final BusinessPartnerLookupApi businessPartnerLookupApi;
	private final DomainEventPublisher eventPublisher;

	@Transactional(readOnly = true)
	@Override
	public DeviceSellingView getDeviceSellingDetails(Integer deviceId) {
		Device device = deviceRepository.getById(deviceId);
		Optional<Integer> buyerBusinessPartnerId = Optional.ofNullable(device.getBuyerBusinessPartnerId());

		return DeviceSellingView.builder()
			.price(Money.toDouble(device.getSellingPrice()))
			.buyer(buyerBusinessPartnerId.map(businessPartnerLookupApi::getBusinessPartner).orElse(null))
			.date(device.getSellingDate())
			.build();
	}

	@Transactional
	@Override
	public void setSellingDetails(Integer deviceId, SetDeviceSellingDetailsCommand command, Actor actor) {
		Device device = deviceRepository.getById(deviceId);

		device.changeSellingDetails(command.getSellingDate(), Money.of(command.getSellingPrice()), actor);

		deviceRepository.save(device);
		eventPublisher.publishEventsOf(device);
	}
}