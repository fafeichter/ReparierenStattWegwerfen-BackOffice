package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.extraction;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountry;
import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 10.07.2026
 */
@Value
@Builder
public class BusinessPartnerAddressFromShippingLabel {

	String firstName;
	String lastName;
	String street;
	String houseNumber;
	String zipCode;
	String city;
	BusinessPartnerAddressCountry country;
}