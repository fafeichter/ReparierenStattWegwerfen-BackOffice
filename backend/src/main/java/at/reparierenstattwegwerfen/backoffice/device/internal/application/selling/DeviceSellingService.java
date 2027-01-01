package at.reparierenstattwegwerfen.backoffice.device.internal.application.selling;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerLookupApi;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.*;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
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
	public DeviceSellingDetails getDeviceSellingDetails(Integer deviceId) {
		Device device = deviceRepository.getById(DeviceId.of(deviceId));
		Optional<BusinessPartnerId> buyerBusinessPartnerId = Optional.ofNullable(device.getBuyerBusinessPartnerId());

		return DeviceSellingDetails.builder()
			.price(Money.amountOrNull(device.getSellingDetails().getPrice()))
			.buyer(buyerBusinessPartnerId.map(businessPartnerLookupApi::getBusinessPartner).orElse(null))
			.date(device.getSellingDetails().getDate())
			.build();
	}

	@Transactional(readOnly = true)
	@Override
	public NamedIdRef getBuyer(Integer deviceId) {
		return Optional.ofNullable(deviceRepository.getBuyerId(DeviceId.of(deviceId)))
			.map(businessPartnerLookupApi::getBusinessPartner)
			.orElse(null);
	}

	@Transactional
	@Override
	public void setSellingDetails(Integer deviceId, SetDeviceSellingDetailsCommand command, Actor actor) {
		Device device = deviceRepository.getById(DeviceId.of(deviceId));
		Optional<Money> sellingPrice = Money.ofNullable(command.getSellingPrice());

		if (device.changeSellingDetails(command.getSellingDate(), sellingPrice.orElse(null), actor)) {
			deviceRepository.save(device);
			eventPublisher.publishEventsOf(device);
		}
	}
}