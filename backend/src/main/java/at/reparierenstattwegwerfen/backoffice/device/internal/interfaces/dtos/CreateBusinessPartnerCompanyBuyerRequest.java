package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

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
public class CreateBusinessPartnerCompanyBuyerRequest {

	@Valid
	@NotNull
	private final CompanyRequest company;

	@Valid
	@NotNull
	private final ContactPersonRequest contactPerson;

	@Valid
	@NotNull
	private final AddressRequest address;

	@Data
	public static class CompanyRequest {

		@NotEmpty
		@Size(max = 256)
		private final String name;

		@NotEmpty
		@Size(min = 8, max = 32)
		private final String uid;
	}

	@Data
	public static class ContactPersonRequest {

		@NotEmpty
		@Size(max = 256)
		private final String firstName;

		@NotEmpty
		@Size(max = 256)
		private final String lastName;
	}

	@Data
	public static class AddressRequest {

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