package at.reparierenstattwegwerfen.backoffice.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;


/**
 * @author Fabian Feichter
 * @since 13.07.2026
 */
public interface BusinessPartnerCreationApi {

	Integer createBusinessPartnerPerson(CreateBusinessPartnerPersonCommand businessPartnerPerson, Actor actor);

	Integer createBusinessPartnerCompany(CreateBusinessPartnerCompanyCommand businessPartnerCompany, Actor actor);

	Integer createBusinessPartnerPlaceholder(CreateBusinessPartnerPlaceholderCommand businessPartnerPlaceholder, Actor actor);

	Integer getAsGoodAsNewBusinessPartnerId();
}