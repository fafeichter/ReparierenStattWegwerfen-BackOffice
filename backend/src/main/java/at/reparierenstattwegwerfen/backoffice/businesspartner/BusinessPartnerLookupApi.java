package at.reparierenstattwegwerfen.backoffice.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
public interface BusinessPartnerLookupApi {

	NamedIdRef getBusinessPartner(BusinessPartnerId businessPartnerId);
}