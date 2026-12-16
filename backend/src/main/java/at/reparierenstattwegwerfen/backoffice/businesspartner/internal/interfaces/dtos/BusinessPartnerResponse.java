package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.swagger.v3.oas.annotations.media.DiscriminatorMapping;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * @author Fabian Feichter
 * @since 16.06.2026
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "type")
@JsonSubTypes({
	@JsonSubTypes.Type(value = BusinessPartnerPersonResponse.class, name = "PERSON"),
	@JsonSubTypes.Type(value = BusinessPartnerCompanyResponse.class, name = "COMPANY")
})
@JsonPropertyOrder({"type", "id", "name"})
@Schema(
	oneOf = {BusinessPartnerPersonResponse.class, BusinessPartnerCompanyResponse.class},
	discriminatorProperty = "type",
	discriminatorMapping = {
		@DiscriminatorMapping(value = "PERSON", schema = BusinessPartnerPersonResponse.class),
		@DiscriminatorMapping(value = "COMPANY", schema = BusinessPartnerCompanyResponse.class)
	}
)
public sealed interface BusinessPartnerResponse permits BusinessPartnerPersonResponse, BusinessPartnerCompanyResponse {

	@NotNull
	BusinessPartnerTypeResponse getType();

	Integer getId();

	String getFirstName();

	String getLastName();

	Boolean getScammer();

	BusinessPartnerAddressResponse getAddress();
}