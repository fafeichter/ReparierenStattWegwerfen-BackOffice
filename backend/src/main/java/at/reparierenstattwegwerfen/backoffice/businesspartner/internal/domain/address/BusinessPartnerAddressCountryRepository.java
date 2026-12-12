package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 13.10.2026
 */
public interface BusinessPartnerAddressCountryRepository {
	List<BusinessPartnerAddressCountry> getAllBusinessPartnerAddressCountries();

	BusinessPartnerAddressCountry getBusinessPartnerAddressCountryById(Integer businessPartnerAddressId);

	BusinessPartnerAddressCountry getBusinessPartnerAddressCountryByCode(String businessPartnerAddressCode);
}
