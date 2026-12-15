package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.businesspartner;

import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class CreateBusinessPartnerPersonBuyerCommand {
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