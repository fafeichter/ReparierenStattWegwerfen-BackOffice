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
	@JsonSubTypes.Type(value = BusinessPartnerPersonDetailResponse.class, name = "PERSON"),
	@JsonSubTypes.Type(value = BusinessPartnerCompanyDetailResponse.class, name = "COMPANY")
})
@JsonPropertyOrder({"type", "id", "name"})
@Schema(
	oneOf = {BusinessPartnerPersonDetailResponse.class, BusinessPartnerCompanyDetailResponse.class},
	discriminatorProperty = "type",
	discriminatorMapping = {
		@DiscriminatorMapping(value = "PERSON", schema = BusinessPartnerPersonDetailResponse.class),
		@DiscriminatorMapping(value = "COMPANY", schema = BusinessPartnerCompanyDetailResponse.class)
	}
)
public sealed interface BusinessPartnerDetailResponse permits BusinessPartnerPersonDetailResponse, BusinessPartnerCompanyDetailResponse {

	@NotNull
	BusinessPartnerTypeResponse getType();

	Integer getId();

	String getFirstName();

	String getLastName();

	String getTelephone();

	String getEmail();

	Boolean getScammer();

	BusinessPartnerAddressResponse getAddress();
}