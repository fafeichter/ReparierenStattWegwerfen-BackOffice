package at.reparierenstattwegwerfen.backoffice.businesspartner;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * @author Fabian Feichter
 * @since 11.12.2026
 */
@Data
public class CreateBusinessPartnerCompanyDto {

	@Valid
	@NotNull
	private CompanyDto company;

	@Valid
	@NotNull
	private ContactPersonDto contactPerson;

	@Valid
	@NotNull
	private AddressDto address;

	@Data
	public static class CompanyDto {

		@NotEmpty
		@Size(max = 256)
		private final String name;

		@NotEmpty
		@Size(min = 8, max = 32)
		private final String uid;
	}

	@Data
	public static class ContactPersonDto {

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