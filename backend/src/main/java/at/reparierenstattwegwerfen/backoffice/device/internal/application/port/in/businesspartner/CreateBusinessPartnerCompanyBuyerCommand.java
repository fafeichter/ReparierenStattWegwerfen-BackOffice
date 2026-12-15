package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.businesspartner;

import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class CreateBusinessPartnerCompanyBuyerCommand {
	Company company;
	ContactPerson contactPerson;
	Address address;

	@Value
	@Builder
	public static class Company {
		String name;
		String uid;
	}

	@Value
	@Builder
	public static class ContactPerson {
		String firstName;
		String lastName;
	}

	@Value
	@Builder
	public static class Address {
		String street;
		String houseNumber;
		String zipCode;
		String city;
		Integer countryId;
	}
}