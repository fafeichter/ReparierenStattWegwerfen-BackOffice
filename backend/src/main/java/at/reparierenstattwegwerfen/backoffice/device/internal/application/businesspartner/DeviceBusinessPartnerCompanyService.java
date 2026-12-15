package at.reparierenstattwegwerfen.backoffice.device.internal.application.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerCreationService;
import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerCompanyCommand;
import at.reparierenstattwegwerfen.backoffice.crossdomainevent.DeviceBusinessPartnerSetAsBuyer;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.businesspartner.CreateBusinessPartnerCompanyBuyerCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.businesspartner.DeviceBusinessPartnerCompanyUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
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
public class DeviceBusinessPartnerCompanyService implements DeviceBusinessPartnerCompanyUseCase {

	private final DeviceRepository deviceRepository;
	private final BusinessPartnerCreationService businessPartnerService;
	private final BusinessPartnerBuyerCommandMapper mapper;
	private final ApplicationEventPublisher events;

	@Transactional
	@Override
	public void createBusinessPartnerCompanyBuyerForDevice(Integer deviceId,
														   CreateBusinessPartnerCompanyBuyerCommand businessPartnerCompany,
														   UserDetails actor) {
		CreateBusinessPartnerCompanyCommand businessPartnerCompanyDto = mapper.toPublishedCommand(businessPartnerCompany);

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