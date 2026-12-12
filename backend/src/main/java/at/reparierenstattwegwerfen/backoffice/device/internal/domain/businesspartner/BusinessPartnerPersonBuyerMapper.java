package at.reparierenstattwegwerfen.backoffice.device.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerPersonDto;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.CreateBusinessPartnerPersonBuyerDto;
import org.mapstruct.Mapper;

/**
 * @author Fabian Feichter
 * @since 11.12.2026
 */
@Mapper
public interface BusinessPartnerPersonBuyerMapper {

	CreateBusinessPartnerPersonDto toBusinessPartnerDomain(CreateBusinessPartnerPersonBuyerDto source);

	CreateBusinessPartnerPersonDto.PersonDto toPersonDto(CreateBusinessPartnerPersonBuyerDto.PersonDto source);

	CreateBusinessPartnerPersonDto.AddressDto toAddressDto(CreateBusinessPartnerPersonBuyerDto.AddressDto source);
}