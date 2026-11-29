package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 13.10.2026
 */
public interface BusinessPartnerAddressCountryRepository {
	List<BusinessPartnerAddressCountry> findAll();

	BusinessPartnerAddressCountry getById(Integer id);

	BusinessPartnerAddressCountry getByCode(String code);
}
