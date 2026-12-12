package at.reparierenstattwegwerfen.backoffice.businesspartner;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * @author Fabian Feichter
 * @since 16.06.2026
 */
@Data
public class CreateBusinessPartnerPersonDto {

	@Valid
	@NotNull
	private PersonDto person;

	@Valid
	@NotNull
	private AddressDto address;

	@Data
	public static class PersonDto {

		@NotEmpty
		@Size(max = 256)
		private final String firstName;

		@NotEmpty
		@Size(max = 256)
		private final String lastName;
	}

	@Data
	public static class AddressDto {

		@NotBlank
		@Size(max = 256)
		String street;

		@NotBlank
		@Size(max = 256)
		String houseNumber;

		@NotBlank
		@Size(max = 256)
		String zipCode;

		@NotBlank
		@Size(max = 256)
		String city;

		@NotNull
		Integer countryId;
	}
}