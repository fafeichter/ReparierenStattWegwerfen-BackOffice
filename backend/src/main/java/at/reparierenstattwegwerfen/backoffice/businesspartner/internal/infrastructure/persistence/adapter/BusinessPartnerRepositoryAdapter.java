package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartner;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.BusinessPartnerRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.mapper.BusinessPartnerPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.model.BusinessPartnerEntity;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.repository.SpringDataBusinessPartnerRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

/**
 * @author Fabian Feichter
 * @since 13.10.2026
 */
@Repository
@RequiredArgsConstructor
public class BusinessPartnerRepositoryAdapter implements BusinessPartnerRepository {
	private final SpringDataBusinessPartnerRepository jpaRepository;
	private final BusinessPartnerPersistenceMapper mapper;

	@Override
	public Page<BusinessPartner> searchBusinessPartners(Pageable page) {
		return jpaRepository.search(page)
			.map(this::toDomain);
	}

	@Override
	public BusinessPartner getBusinessPartnerDetails(Integer businessPartnerId) {
		return toDomain(jpaRepository.getBusinessPartnerDetails(businessPartnerId));
	}

	@Override
	public BusinessPartner getBusinessPartnerById(Integer businessPartnerId) {
		// findById instead of getReferenceById: BusinessPartnerEntity is abstract (JOINED inheritance),
		// so Hibernate can't use an enhanced proxy and would need a runtime-generated HibernateProxy,
		// which is not possible in a GraalVM native image.
		return toDomain(jpaRepository.findById(businessPartnerId)
			.orElseThrow(() -> new EntityNotFoundException("BusinessPartner " + businessPartnerId + " not found")));
	}

	@Override
	public BusinessPartner saveBusinessPartner(BusinessPartner businessPartner) {
		return toDomain(jpaRepository.save(mapper.toEntity(businessPartner)));
	}

	@Override
	public void markBusinessPartnerAsScammer(Integer businessPartnerId) {
		jpaRepository.markBusinessPartnerAsScammer(businessPartnerId);
	}

	@Override
	public void unmarkBusinessPartnerAsScammer(Integer businessPartnerId) {
		jpaRepository.unmarkBusinessPartnerAsScammer(businessPartnerId);
	}

	private BusinessPartner toDomain(BusinessPartnerEntity entity) {
		return entity != null ? mapper.toDomain((BusinessPartnerEntity) Hibernate.unproxy(entity)) : null;
	}
}