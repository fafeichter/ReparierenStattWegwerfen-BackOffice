package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.mapper;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.extraction.BusinessPartnerAddressFromShippingLabel;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.model.BusinessPartnerAddressLlmResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 *
 * @author Fabian Feichter
 * @since 05.12.2026
 */
@Mapper(uses = BusinessPartnerAddressCountryReferenceResolver.class)
public interface BusinessPartnerAddressExtractionMapper {

	@Mapping(target = "country", source = "countryCode", qualifiedByName = "country")
	BusinessPartnerAddressFromShippingLabel toDomain(BusinessPartnerAddressLlmResponse response);
}