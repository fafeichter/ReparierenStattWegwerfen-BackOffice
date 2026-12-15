package at.reparierenstattwegwerfen.backoffice.device.internal.application.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerCreationApi;
import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerPersonCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.DomainEventPublisher;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.businesspartner.CreateBusinessPartnerPersonBuyerCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.businesspartner.DeviceBusinessPartnerPersonUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.RequiredArgsConstructor;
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
	private final BusinessPartnerCreationApi businessPartnerCreationApi;
	private final BusinessPartnerBuyerCommandMapper mapper;
	private final DomainEventPublisher eventPublisher;

	@Transactional
	@Override
	public void createBuyerBusinessPartnerPersonForDevice(Integer deviceId,
														  CreateBusinessPartnerPersonBuyerCommand businessPartnerPerson,
														  Actor actor) {
		CreateBusinessPartnerPersonCommand publishedCommand = mapper.toPublishedCommand(businessPartnerPerson);

		Integer buyerBusinessPartnerId = businessPartnerCreationApi.createBusinessPartnerPerson(publishedCommand, actor);

		Device device = deviceRepository.getById(deviceId);
		device.assignBuyer(buyerBusinessPartnerId, actor);

		deviceRepository.save(device);
		eventPublisher.publishEventsOf(device);
	}
}