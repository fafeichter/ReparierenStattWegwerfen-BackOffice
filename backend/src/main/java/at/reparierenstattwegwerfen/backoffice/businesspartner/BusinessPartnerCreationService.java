package at.reparierenstattwegwerfen.backoffice.businesspartner;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * @author Fabian Feichter
 * @since 13.07.2026
 */
public interface BusinessPartnerCreationService {

	Integer createBusinessPartnerPerson(CreateBusinessPartnerPersonCommand businessPartnerPerson, UserDetails actor);

	Integer createBusinessPartnerCompany(CreateBusinessPartnerCompanyCommand businessPartnerCompany, UserDetails actor);

	Integer createBusinessPartnerPlaceholder(CreateBusinessPartnerPlaceholderCommand businessPartnerPlaceholder, UserDetails actor);

	Integer getAsGoodAsNewBusinessPartnerId();
}