package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner;

import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public sealed interface BusinessPartnerSummary
	permits BusinessPartnerSummary.Person, BusinessPartnerSummary.Company {

	@Value
	@Builder
	class Person implements BusinessPartnerSummary {
		Integer id;
		String firstName;
		String lastName;
		Boolean scammer;
		BusinessPartnerAddressDetails address;
	}

	@Value
	@Builder
	class Company implements BusinessPartnerSummary {
		Integer id;
		String name;
		String uid;
		String firstName;
		String lastName;
		Boolean scammer;
		BusinessPartnerAddressDetails address;
	}
}