package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in;

import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class BusinessPartnerAddressCountryDetails {
	Integer id;
	String name;
	String code;
}