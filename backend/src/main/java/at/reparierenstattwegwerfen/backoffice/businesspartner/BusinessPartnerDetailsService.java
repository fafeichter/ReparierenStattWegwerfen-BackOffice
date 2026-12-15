package at.reparierenstattwegwerfen.backoffice.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
public interface BusinessPartnerDetailsService {

	NamedIdRef getBusinessPartner(Integer businessPartnerId);
}