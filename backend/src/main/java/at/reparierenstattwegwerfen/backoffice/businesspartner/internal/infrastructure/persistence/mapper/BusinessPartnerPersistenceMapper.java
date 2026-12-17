package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartner;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerCompany;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerPerson;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.EmailAddress;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.PhoneNumber;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.entity.BusinessPartnerCompanyEntity;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.entity.BusinessPartnerEntity;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.entity.BusinessPartnerPersonEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Component
@RequiredArgsConstructor
public class BusinessPartnerPersistenceMapper {

	private final BusinessPartnerAddressPersistenceMapper addressMapper;

	public BusinessPartner toDomain(BusinessPartnerEntity entity) {
		BusinessPartner businessPartner = switch (entity) {
			case BusinessPartnerPersonEntity person -> BusinessPartnerPerson.reconstitute()
				.id(person.getId())
				.firstName(person.getFirstName())
				.lastName(person.getLastName())
				.telephone(PhoneNumber.ofNullable(person.getTelephone()))
				.email(EmailAddress.ofNullable(person.getEmail()))
				.scammer(Boolean.TRUE.equals(person.getScammer()))
				.address(addressMapper.toDomain(person.getAddress()))
				.build();
			case BusinessPartnerCompanyEntity company -> BusinessPartnerCompany.reconstitute()
				.id(company.getId())
				.name(company.getName())
				.uid(company.getUid())
				.firstName(company.getFirstName())
				.lastName(company.getLastName())
				.telephone(PhoneNumber.ofNullable(company.getTelephone()))
				.email(EmailAddress.ofNullable(company.getEmail()))
				.scammer(Boolean.TRUE.equals(company.getScammer()))
				.address(addressMapper.toDomain(company.getAddress()))
				.build();
			default -> throw new IllegalArgumentException("Unsupported business partner entity " + entity.getClass());
		};
		businessPartner.restoreVersion(entity.getVersion());
		return businessPartner;
	}

	public BusinessPartnerEntity toEntity(BusinessPartner domain) {
		BusinessPartnerEntity entity = switch (domain) {
			case BusinessPartnerPerson _ -> new BusinessPartnerPersonEntity();
			case BusinessPartnerCompany company -> {
				BusinessPartnerCompanyEntity companyEntity = new BusinessPartnerCompanyEntity();
				companyEntity.setName(company.getName());
				companyEntity.setUid(company.getUid());
				yield companyEntity;
			}
		};
		entity.setId(domain.getId());
		entity.setVersion(domain.getVersion());
		entity.setFirstName(domain.getFirstName());
		entity.setLastName(domain.getLastName());
		entity.setTelephone(PhoneNumber.valueOrNull(domain.getTelephone()));
		entity.setEmail(EmailAddress.valueOrNull(domain.getEmail()));
		entity.setScammer(domain.isScammer());
		entity.setAddress(addressMapper.toEntity(domain.getAddress()));

		return entity;
	}
}