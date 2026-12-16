package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.address;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface BusinessPartnerAddressCountryUseCase {

	List<BusinessPartnerAddressCountryDetails> getAllCountries();
}