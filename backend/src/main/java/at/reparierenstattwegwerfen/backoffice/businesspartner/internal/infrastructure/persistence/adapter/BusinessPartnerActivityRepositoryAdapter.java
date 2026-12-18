package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivity;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.mapper.BusinessPartnerActivityPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.repository.SpringDataBusinessPartnerActivityRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Repository
@RequiredArgsConstructor
public class BusinessPartnerActivityRepositoryAdapter implements BusinessPartnerActivityRepository {

	private final SpringDataBusinessPartnerActivityRepository jpaRepository;
	private final BusinessPartnerActivityPersistenceMapper mapper;

	@Override
	public BusinessPartnerActivity getById(Integer activityId) {
		return mapper.toDomain(jpaRepository.getReferenceById(activityId));
	}

	@Override
	public List<BusinessPartnerActivity> getAllByBusinessPartnerId(BusinessPartnerId businessPartnerId) {
		return jpaRepository.getBusinessPartnerActivitiesForBusinessPartner(businessPartnerId.value())
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public BusinessPartnerActivity save(BusinessPartnerActivity activity) {
		return mapper.toDomain(jpaRepository.save(mapper.toEntity(activity)));
	}
}