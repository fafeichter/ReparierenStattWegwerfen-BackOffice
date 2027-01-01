package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface BusinessPartnerUseCase {

	BusinessPartnerDetails getDetails(Integer businessPartnerId);

	BusinessPartnerAddressDetails getAddress(Integer businessPartnerId);

	void markAsScammer(Integer businessPartnerId, Actor actor);

	void unmarkAsScammer(Integer businessPartnerId, Actor actor);
}