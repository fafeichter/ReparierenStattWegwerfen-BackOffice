package at.reparierenstattwegwerfen.backoffice.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;


/**
 * @author Fabian Feichter
 * @since 13.07.2026
 */
public interface BusinessPartnerCreationApi {

	BusinessPartnerId createBusinessPartnerPerson(CreateBusinessPartnerPersonCommand businessPartnerPerson, Actor actor);

	BusinessPartnerId createBusinessPartnerCompany(CreateBusinessPartnerCompanyCommand businessPartnerCompany, Actor actor);

	BusinessPartnerId createBusinessPartnerPlaceholder(CreateBusinessPartnerPlaceholderCommand businessPartnerPlaceholder, Actor actor);

	BusinessPartnerId getAsGoodAsNewBusinessPartnerId();
}