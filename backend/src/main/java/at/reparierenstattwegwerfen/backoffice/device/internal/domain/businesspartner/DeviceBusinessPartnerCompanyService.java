package at.reparierenstattwegwerfen.backoffice.device.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerCreationService;
import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerCompanyDto;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBusinessPartnerSetAsBuyer;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.CreateBusinessPartnerCompanyBuyerDto;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Fabian Feichter
 * @since 11.12.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceBusinessPartnerCompanyService {

	private final DeviceRepository deviceRepository;
	private final BusinessPartnerCreationService businessPartnerService;
	private final BusinessPartnerCompanyBuyerMapper mapper;
	private final ApplicationEventPublisher events;

	@Transactional
	public void createBusinessPartnerCompanyBuyerForDevice(Integer deviceId,
														   CreateBusinessPartnerCompanyBuyerDto businessPartnerCompany,
														   UserDetails actor) {
		CreateBusinessPartnerCompanyDto businessPartnerCompanyDto = mapper.toBusinessPartnerDomain(businessPartnerCompany);

		Integer buyerBusinessPartnerId = businessPartnerService.createBusinessPartnerCompany(businessPartnerCompanyDto,
			actor);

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