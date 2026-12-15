package at.reparierenstattwegwerfen.backoffice.device.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerCreationService;
import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerPersonDto;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBusinessPartnerSetAsBuyer;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.CreateBusinessPartnerPersonBuyerDto;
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
public class DeviceBusinessPartnerPersonService {

	private final DeviceRepository deviceRepository;
	private final BusinessPartnerCreationService businessPartnerService;
	private final BusinessPartnerPersonBuyerMapper mapper;
	private final ApplicationEventPublisher events;

	@Transactional
	public void createBuyerBusinessPartnerPersonForDevice(Integer deviceId,
														  CreateBusinessPartnerPersonBuyerDto businessPartnerPerson,
														  UserDetails actor) {
		CreateBusinessPartnerPersonDto businessPartnerPersonDto = mapper.toBusinessPartnerDomain(businessPartnerPerson);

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