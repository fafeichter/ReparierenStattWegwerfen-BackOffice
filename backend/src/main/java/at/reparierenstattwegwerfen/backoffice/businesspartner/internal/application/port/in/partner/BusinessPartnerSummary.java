package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.partner;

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
	public static class Person implements BusinessPartnerSummary {
		Integer id;
		String firstName;
		String lastName;
		Boolean scammer;
		BusinessPartnerAddressView address;
	}

	@Value
	@Builder
	public static class Company implements BusinessPartnerSummary {
		Integer id;
		String name;
		String uid;
		String firstName;
		String lastName;
		Boolean scammer;
		BusinessPartnerAddressView address;
	}
}