package at.reparierenstattwegwerfen.backoffice.device.internal.application.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerCreationService;
import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerPersonCommand;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBusinessPartnerSetAsBuyer;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.businesspartner.CreateBusinessPartnerPersonBuyerCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.businesspartner.DeviceBusinessPartnerPersonUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Fabian Feichter
 * @since 10.07.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceBusinessPartnerPersonService implements DeviceBusinessPartnerPersonUseCase {

	private final DeviceRepository deviceRepository;
	private final BusinessPartnerCreationService businessPartnerService;
	private final BusinessPartnerBuyerCommandMapper mapper;
	private final ApplicationEventPublisher events;

	@Transactional
	@Override
	public void createBuyerBusinessPartnerPersonForDevice(Integer deviceId,
														  CreateBusinessPartnerPersonBuyerCommand businessPartnerPerson,
														  UserDetails actor) {
		CreateBusinessPartnerPersonCommand businessPartnerPersonDto = mapper.toPublishedCommand(businessPartnerPerson);

		Integer buyerBusinessPartnerId = businessPartnerService.createBusinessPartnerPerson(businessPartnerPersonDto, actor);

		Device device = deviceRepository.getDeviceById(deviceId);
		device.setBuyerBusinessPartnerId(buyerBusinessPartnerId);
		deviceRepository.saveDevice(device);

		DeviceBusinessPartnerSetAsBuyer businessPartnerSetAsBuyerEvent = DeviceBusinessPartnerSetAsBuyer.builder()
			.source(this)
			.actor(actor)
			.buyerBusinessPartnerId(buyerBusinessPartnerId)
			.deviceId(deviceId)
			.build();
		events.publishEvent(businessPartnerSetAsBuyerEvent);
	}
}