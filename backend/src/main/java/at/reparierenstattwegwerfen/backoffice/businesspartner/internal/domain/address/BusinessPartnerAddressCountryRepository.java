package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface BusinessPartnerAddressCountryRepository {

	List<BusinessPartnerAddressCountry> getAll();

	BusinessPartnerAddressCountry getById(Integer countryId);

	BusinessPartnerAddressCountry getByCode(String countryCode);
}