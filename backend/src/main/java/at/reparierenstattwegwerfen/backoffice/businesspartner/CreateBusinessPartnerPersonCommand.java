package at.reparierenstattwegwerfen.backoffice.businesspartner;

import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 16.06.2026
 */
@Value
@Builder
public class CreateBusinessPartnerPersonCommand {
	Person person;
	Address address;

	@Value
	@Builder
	public static class Person {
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