package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface BusinessPartnerUseCase {

	BusinessPartnerDetails getBusinessPartnerDetails(Integer businessPartnerId);

	void markBusinessPartnerAsScammer(Integer businessPartnerId, UserDetails actor);

	void unmarkBusinessPartnerAsScammer(Integer businessPartnerId, UserDetails actor);
}