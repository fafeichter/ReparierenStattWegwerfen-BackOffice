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
	@JsonSubTypes.Type(value = BusinessPartnerPersonDetailDto.class, name = "PERSON"),
	@JsonSubTypes.Type(value = BusinessPartnerCompanyDetailDto.class, name = "COMPANY")
})
@JsonPropertyOrder({"type", "id", "name"})
@Schema(
	oneOf = {BusinessPartnerPersonDetailDto.class, BusinessPartnerCompanyDetailDto.class},
	discriminatorProperty = "type",
	discriminatorMapping = {
		@DiscriminatorMapping(value = "PERSON", schema = BusinessPartnerPersonDetailDto.class),
		@DiscriminatorMapping(value = "COMPANY", schema = BusinessPartnerCompanyDetailDto.class)
	}
)
public sealed interface BusinessPartnerDetailDto permits BusinessPartnerPersonDetailDto, BusinessPartnerCompanyDetailDto {

	@NotNull
	BusinessPartnerType getType();

	Integer getId();

	String getFirstName();

	String getLastName();

	String getTelephone();

	String getEmail();

	Boolean getScammer();

	BusinessPartnerAddressDto getAddress();
}