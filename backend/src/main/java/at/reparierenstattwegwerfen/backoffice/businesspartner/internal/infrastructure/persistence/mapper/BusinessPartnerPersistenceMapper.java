package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartner;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartnerCompany;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartnerPerson;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.model.BusinessPartnerCompanyEntity;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.model.BusinessPartnerEntity;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.model.BusinessPartnerPersonEntity;
import org.mapstruct.Mapper;
import org.mapstruct.SubclassExhaustiveStrategy;
import org.mapstruct.SubclassMapping;

/**
 * @author Fabian Feichter
 * @since 13.10.2026
 */
@Mapper(subclassExhaustiveStrategy = SubclassExhaustiveStrategy.RUNTIME_EXCEPTION)
public interface BusinessPartnerPersistenceMapper {

	@SubclassMapping(source = BusinessPartnerPersonEntity.class, target = BusinessPartnerPerson.class)
	@SubclassMapping(source = BusinessPartnerCompanyEntity.class, target = BusinessPartnerCompany.class)
	BusinessPartner toDomain(BusinessPartnerEntity entity);

	@SubclassMapping(source = BusinessPartnerPerson.class, target = BusinessPartnerPersonEntity.class)
	@SubclassMapping(source = BusinessPartnerCompany.class, target = BusinessPartnerCompanyEntity.class)
	BusinessPartnerEntity toEntity(BusinessPartner domain);
}