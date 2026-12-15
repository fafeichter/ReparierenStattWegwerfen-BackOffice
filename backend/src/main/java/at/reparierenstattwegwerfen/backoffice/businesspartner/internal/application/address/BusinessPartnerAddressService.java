package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.address;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.BusinessPartnerEventPublisher;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.address.BusinessPartnerAddressUseCase;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressExtractionPort;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressFromShippingLabel;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartner;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Service
@RequiredArgsConstructor
public class BusinessPartnerAddressService implements BusinessPartnerAddressUseCase {

	private final BusinessPartnerRepository businessPartnerRepository;
	private final BusinessPartnerAddressExtractionPort addressExtractionPort;
	private final TransactionTemplate transactionTemplate;
	private final BusinessPartnerEventPublisher eventPublisher;

	@Override
	public void extractAddressFromImage(Integer businessPartnerId, byte[] shippingLabelImage) {
		BusinessPartnerAddressFromShippingLabel label = addressExtractionPort.extractAddress(shippingLabelImage);

		transactionTemplate.executeWithoutResult(_ -> {
			BusinessPartner businessPartner = businessPartnerRepository.getById(businessPartnerId);
			businessPartner.applyShippingLabel(label);

			BusinessPartner saved = businessPartnerRepository.save(businessPartner);
			saved.recordShippingLabelApplied(Actor.system());
			eventPublisher.publishPendingEvents(saved);
		});
	}
}