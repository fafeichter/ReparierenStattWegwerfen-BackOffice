package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner;

import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public sealed interface BusinessPartnerDetails
	permits BusinessPartnerDetails.Person, BusinessPartnerDetails.Company {

	@Value
	@Builder
	public static class Person implements BusinessPartnerDetails {
		Integer id;
		String firstName;
		String lastName;
		String telephone;
		String email;
		Boolean scammer;
		BusinessPartnerAddressDetails address;
	}

	@Value
	@Builder
	public static class Company implements BusinessPartnerDetails {
		Integer id;
		String name;
		String uid;
		String firstName;
		String lastName;
		String telephone;
		String email;
		Boolean scammer;
		BusinessPartnerAddressDetails address;
	}
}