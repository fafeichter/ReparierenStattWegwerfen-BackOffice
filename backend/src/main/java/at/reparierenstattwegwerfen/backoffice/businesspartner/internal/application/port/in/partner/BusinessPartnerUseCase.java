package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.partner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface BusinessPartnerUseCase {

	BusinessPartnerView getDetails(Integer businessPartnerId);

	void markAsScammer(Integer businessPartnerId, Actor actor);

	void unmarkAsScammer(Integer businessPartnerId, Actor actor);
}