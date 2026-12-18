package at.reparierenstattwegwerfen.backoffice.device.internal.application.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerCreationApi;
import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerCompanyCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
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
	private final BusinessPartnerCreationApi businessPartnerCreationApi;
	private final BusinessPartnerBuyerCommandMapper mapper;
	private final DomainEventPublisher eventPublisher;

	@Transactional
	@Override
	public void createBusinessPartnerCompanyBuyerForDevice(Integer deviceId,
														   CreateBusinessPartnerCompanyBuyerCommand businessPartnerCompany,
														   Actor actor) {
		CreateBusinessPartnerCompanyCommand publishedCommand = mapper.toPublishedCommand(businessPartnerCompany);

		BusinessPartnerId buyerBusinessPartnerId = businessPartnerCreationApi.createBusinessPartnerCompany(publishedCommand, actor);

		Device device = deviceRepository.getById(DeviceId.of(deviceId));
		device.assignBuyer(buyerBusinessPartnerId, actor);

		deviceRepository.save(device);
		eventPublisher.publishEventsOf(device);
	}
}