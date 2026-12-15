package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerAddress;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.entity.BusinessPartnerAddressEntity;
import org.mapstruct.Mapper;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Mapper
public interface BusinessPartnerAddressPersistenceMapper {

	BusinessPartnerAddress toDomain(BusinessPartnerAddressEntity entity);

	BusinessPartnerAddressEntity toEntity(BusinessPartnerAddress domain);
}