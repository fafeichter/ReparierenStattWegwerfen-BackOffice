package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerLookupApi;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.BusinessPartnerEventPublisher;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.partner.BusinessPartnerUseCase;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.partner.BusinessPartnerView;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartner;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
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
	private final BusinessPartnerViewMapper viewMapper;
	private final BusinessPartnerEventPublisher eventPublisher;

	@Transactional(readOnly = true)
	@Override
	public NamedIdRef getBusinessPartner(Integer businessPartnerId) {
		return NamedIdRef.from(businessPartnerRepository.getById(businessPartnerId));
	}

	@Transactional(readOnly = true)
	@Override
	public BusinessPartnerView getDetails(Integer businessPartnerId) {
		return viewMapper.toView(businessPartnerRepository.getByIdWithAddress(businessPartnerId));
	}

	@Transactional
	@Override
	public void markAsScammer(Integer businessPartnerId, Actor actor) {
		BusinessPartner businessPartner = businessPartnerRepository.getById(businessPartnerId);
		businessPartner.markAsScammer(actor);
		businessPartnerRepository.save(businessPartner);
		eventPublisher.publishPendingEvents(businessPartner);
	}

	@Transactional
	@Override
	public void unmarkAsScammer(Integer businessPartnerId, Actor actor) {
		BusinessPartner businessPartner = businessPartnerRepository.getById(businessPartnerId);
		businessPartner.unmarkAsScammer(actor);
		businessPartnerRepository.save(businessPartner);
		eventPublisher.publishPendingEvents(businessPartner);
	}
}