package at.reparierenstattwegwerfen.backoffice.device.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerCompanyDto;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.CreateBusinessPartnerCompanyBuyerDto;
import org.mapstruct.Mapper;

/**
 * @author Fabian Feichter
 * @since 11.12.2026
 */
@Mapper
public interface BusinessPartnerCompanyBuyerMapper {

	CreateBusinessPartnerCompanyDto toBusinessPartnerDomain(CreateBusinessPartnerCompanyBuyerDto source);

	CreateBusinessPartnerCompanyDto.CompanyDto toCompanyDto(CreateBusinessPartnerCompanyBuyerDto.CompanyDto source);

	CreateBusinessPartnerCompanyDto.AddressDto toAddressDto(CreateBusinessPartnerCompanyBuyerDto.AddressDto source);
}