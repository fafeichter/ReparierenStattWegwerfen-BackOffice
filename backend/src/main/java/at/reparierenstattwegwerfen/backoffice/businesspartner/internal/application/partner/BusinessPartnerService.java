package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerLookupApi;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartner;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Service
@RequiredArgsConstructor
public class BusinessPartnerService implements BusinessPartnerUseCase, BusinessPartnerLookupApi {

	private final BusinessPartnerRepository businessPartnerRepository;
	private final BusinessPartnerDetailsMapper detailsMapper;
	private final DomainEventPublisher eventPublisher;

	@Transactional(readOnly = true)
	@Override
	public NamedIdRef getBusinessPartner(BusinessPartnerId businessPartnerId) {
		return NamedIdRef.from(businessPartnerRepository.getById(businessPartnerId));
	}

	@Transactional(readOnly = true)
	@Override
	public BusinessPartnerDetails getDetails(Integer businessPartnerId) {
		BusinessPartner businessPartner = businessPartnerRepository.getByIdWithAddress(BusinessPartnerId.of(businessPartnerId));
		return detailsMapper.toDetails(businessPartner);
	}

	@Transactional(readOnly = true)
	@Override
	public BusinessPartnerAddressDetails getAddress(Integer businessPartnerId) {
		return detailsMapper.toAddressDetails(businessPartnerRepository.getAddress(BusinessPartnerId.of(businessPartnerId)));
	}

	@Transactional
	@Override
	public void markAsScammer(Integer businessPartnerId, Actor actor) {
		BusinessPartner businessPartner = businessPartnerRepository.getById(BusinessPartnerId.of(businessPartnerId));
		businessPartner.markAsScammer(actor);

		businessPartnerRepository.save(businessPartner);
		eventPublisher.publishEventsOf(businessPartner);
	}

	@Transactional
	@Override
	public void unmarkAsScammer(Integer businessPartnerId, Actor actor) {
		BusinessPartner businessPartner = businessPartnerRepository.getById(BusinessPartnerId.of(businessPartnerId));
		businessPartner.unmarkAsScammer(actor);

		businessPartnerRepository.save(businessPartner);
		eventPublisher.publishEventsOf(businessPartner);
	}
}