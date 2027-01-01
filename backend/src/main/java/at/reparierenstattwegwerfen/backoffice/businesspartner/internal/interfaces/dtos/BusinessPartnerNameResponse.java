package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 01.01.2027
 */
@Value
@Builder
public class BusinessPartnerNameResponse {

	@NotBlank
	@Size(max = 256)
	String firstName;

	@Size(max = 256)
	String lastName;
}