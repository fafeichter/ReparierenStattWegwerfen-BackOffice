package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.address;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface BusinessPartnerAddressCountryUseCase {

	List<BusinessPartnerAddressCountryView> getAllCountries();
}