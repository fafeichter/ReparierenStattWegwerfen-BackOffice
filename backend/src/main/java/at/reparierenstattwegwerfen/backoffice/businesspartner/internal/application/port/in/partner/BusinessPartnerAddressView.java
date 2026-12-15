package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.partner;

import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class BusinessPartnerAddressView {
	Integer id;
	String street;
	String houseNumber;
	String zipCode;
	String city;
	String country;
}