package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 28.11.2026
 */
@Value
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class BusinessPartnerCompanyResponse implements BusinessPartnerResponse {

	@EqualsAndHashCode.Include
	@NotNull
	Integer id;

	@NotBlank
	@Size(max = 256)
	String name;

	@Size(max = 32)
	String uid;

	@Size(max = 256)
	String firstName;

	@Size(max = 256)
	String lastName;

	@NotNull
	Boolean scammer;

	BusinessPartnerAddressResponse address;

	@Override
	@Schema(allowableValues = "COMPANY")
	public BusinessPartnerTypeResponse getType() {
		return BusinessPartnerTypeResponse.COMPANY;
	}
}