package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartner;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerAddress;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.entity.BusinessPartnerEntity;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.mapper.BusinessPartnerAddressPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.mapper.BusinessPartnerPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.repository.SpringDataBusinessPartnerAddressRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.repository.SpringDataBusinessPartnerRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageResult;
import at.reparierenstattwegwerfen.backoffice.springsupport.PageMapper;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Repository
@RequiredArgsConstructor
public class BusinessPartnerRepositoryAdapter implements BusinessPartnerRepository {

	private final SpringDataBusinessPartnerRepository jpaRepository;
	private final SpringDataBusinessPartnerAddressRepository addressJpaRepository;
	private final BusinessPartnerPersistenceMapper mapper;
	private final BusinessPartnerAddressPersistenceMapper addressMapper;

	@Override
	public PageResult<BusinessPartner> search(PageQuery query) {
		Page<BusinessPartner> page = jpaRepository.search(PageMapper.toPageable(query))
			.map(this::toDomain);

		return PageMapper.toResult(page, query);
	}

	@Override
	public BusinessPartner getByIdWithAddress(BusinessPartnerId businessPartnerId) {
		return toDomain(jpaRepository.getBusinessPartnerDetails(businessPartnerId.value()));
	}

	@Override
	public BusinessPartnerAddress getAddress(BusinessPartnerId businessPartnerId) {
		return addressMapper.toDomain(addressJpaRepository.getAddressOfBusinessPartner(businessPartnerId.value()));
	}

	@Override
	public BusinessPartner getById(BusinessPartnerId businessPartnerId) {
		// findById instead of getReferenceById: BusinessPartnerEntity is abstract (JOINED inheritance),
		// so Hibernate can't use an enhanced proxy and would need a runtime-generated HibernateProxy,
		// which is not possible in a GraalVM native image.
		return toDomain(jpaRepository.findById(businessPartnerId.value())
			.orElseThrow(() -> new EntityNotFoundException("BusinessPartner " + businessPartnerId + " not found")));
	}

	@Override
	public BusinessPartner save(BusinessPartner businessPartner) {
		BusinessPartnerEntity entity = mapper.toEntity(businessPartner);

		if (entity.getAddress() != null) {
			entity.setAddress(addressJpaRepository.save(entity.getAddress()));
		}

		BusinessPartner saved = toDomain(jpaRepository.save(entity));
		businessPartner.restorePersistedAddress(saved.getAddress());

		return saved;
	}

	private BusinessPartner toDomain(BusinessPartnerEntity entity) {
		return entity != null ? mapper.toDomain((BusinessPartnerEntity) Hibernate.unproxy(entity)) : null;
	}
}