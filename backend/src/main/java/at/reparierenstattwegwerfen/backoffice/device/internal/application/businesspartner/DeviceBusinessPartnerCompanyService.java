package at.reparierenstattwegwerfen.backoffice.device.internal.application.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerCreationApi;
import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerCompanyCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.DomainEventPublisher;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.businesspartner.CreateBusinessPartnerCompanyBuyerCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.businesspartner.DeviceBusinessPartnerCompanyUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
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

		Integer buyerBusinessPartnerId = businessPartnerCreationApi.createBusinessPartnerCompany(publishedCommand, actor);

		Device device = deviceRepository.getById(deviceId);
		device.assignBuyer(buyerBusinessPartnerId, actor);

		deviceRepository.save(device);
		eventPublisher.publishEventsOf(device);
	}
}