package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address;

import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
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