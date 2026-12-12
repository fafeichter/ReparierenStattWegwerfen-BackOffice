package at.reparierenstattwegwerfen.backoffice.businesspartner;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * @author Fabian Feichter
 * @since 13.07.2026
 */
public interface BusinessPartnerCreationService {

	Integer createBusinessPartnerPerson(CreateBusinessPartnerPersonDto businessPartnerPerson, UserDetails actor);

	Integer createBusinessPartnerCompany(CreateBusinessPartnerCompanyDto businessPartnerCompany, UserDetails actor);

	Integer createBusinessPartnerPlaceholder(CreateBusinessPartnerPlaceholderDto businessPartnerPlaceholder, UserDetails actor);

	Integer getAsGoodAsNewBusinessPartnerId();
}