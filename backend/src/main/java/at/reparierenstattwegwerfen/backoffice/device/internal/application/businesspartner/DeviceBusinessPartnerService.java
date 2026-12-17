package at.reparierenstattwegwerfen.backoffice.device.internal.application.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerCreationApi;
import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerLookupApi;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 10.07.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceBusinessPartnerService implements DeviceBusinessPartnerUseCase {

	private final DeviceRepository deviceRepository;
	private final BusinessPartnerCreationApi businessPartnerCreationApi;
	private final BusinessPartnerLookupApi businessPartnerLookupApi;
	private final DomainEventPublisher eventPublisher;

	@Transactional(readOnly = true)
	@Override
	public DeviceBusinessPartnersDetails getDevicesOfBusinessPartner(Integer businessPartnerId) {
		List<NamedIdRef> soldDevices = deviceRepository.findAllBySeller(BusinessPartnerId.of(businessPartnerId))
			.stream()
			.map(NamedIdRef::from)
			.toList();
		List<NamedIdRef> boughtDevices = deviceRepository.findAllByBuyer(BusinessPartnerId.of(businessPartnerId))
			.stream()
			.map(NamedIdRef::from)
			.toList();

		return DeviceBusinessPartnersDetails.builder().soldDevices(soldDevices).boughtDevices(boughtDevices).build();
	}

	@Transactional
	@Override
	public NamedIdRef setBuyerToAsGoodAsNew(Integer deviceId, Actor actor) {
		Device device = deviceRepository.getById(DeviceId.of(deviceId));
		BusinessPartnerId asGoodAsNewBusinessPartnerId = businessPartnerCreationApi.getAsGoodAsNewBusinessPartnerId();
		device.assignBuyer(asGoodAsNewBusinessPartnerId, actor);

		deviceRepository.save(device);
		eventPublisher.publishEventsOf(device);

		return businessPartnerLookupApi.getBusinessPartner(asGoodAsNewBusinessPartnerId);
	}

	@Transactional
	@Override
	public void unsetBuyer(Integer deviceId, Actor actor) {
		Device device = deviceRepository.getById(DeviceId.of(deviceId));
		device.removeBuyer(actor);

		deviceRepository.save(device);
		eventPublisher.publishEventsOf(device);
	}
}