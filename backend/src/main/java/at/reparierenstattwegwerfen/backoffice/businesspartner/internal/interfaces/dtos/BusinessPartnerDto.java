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
	@JsonSubTypes.Type(value = BusinessPartnerPersonDto.class, name = "PERSON"),
	@JsonSubTypes.Type(value = BusinessPartnerCompanyDto.class, name = "COMPANY")
})
@JsonPropertyOrder({"type", "id", "name"})
@Schema(
	oneOf = {BusinessPartnerPersonDto.class, BusinessPartnerCompanyDto.class},
	discriminatorProperty = "type",
	discriminatorMapping = {
		@DiscriminatorMapping(value = "PERSON", schema = BusinessPartnerPersonDto.class),
		@DiscriminatorMapping(value = "COMPANY", schema = BusinessPartnerCompanyDto.class)
	}
)
public sealed interface BusinessPartnerDto permits BusinessPartnerPersonDto, BusinessPartnerCompanyDto {

	@NotNull
	BusinessPartnerType getType();

	Integer getId();

	String getFirstName();

	String getLastName();

	Boolean getScammer();

	BusinessPartnerAddressDto getAddress();
}