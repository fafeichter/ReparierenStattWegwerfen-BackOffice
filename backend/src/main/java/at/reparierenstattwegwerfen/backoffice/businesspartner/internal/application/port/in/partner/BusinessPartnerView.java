package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.partner;

import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public sealed interface BusinessPartnerView
	permits BusinessPartnerView.Person, BusinessPartnerView.Company {

	@Value
	@Builder
	public static class Person implements BusinessPartnerView {
		Integer id;
		String firstName;
		String lastName;
		String telephone;
		String email;
		Boolean scammer;
		BusinessPartnerAddressView address;
	}

	@Value
	@Builder
	public static class Company implements BusinessPartnerView {
		Integer id;
		String name;
		String uid;
		String firstName;
		String lastName;
		String telephone;
		String email;
		Boolean scammer;
		BusinessPartnerAddressView address;
	}
}