package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityType;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityTypeCode;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity.BusinessPartnerActivityTypeRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.mapper.BusinessPartnerActivityTypePersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.repository.SpringDataBusinessPartnerActivityTypeRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.ReferenceDataCache;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Repository
@CacheConfig(cacheNames = "businessPartnerActivityTypeRepository", keyGenerator = ReferenceDataCache.KEY_GENERATOR)
@RequiredArgsConstructor
public class BusinessPartnerActivityTypeRepositoryAdapter implements BusinessPartnerActivityTypeRepository {

	private final SpringDataBusinessPartnerActivityTypeRepository jpaRepository;
	private final BusinessPartnerActivityTypePersistenceMapper mapper;

	@Override
	@Cacheable
	public BusinessPartnerActivityType getById(Integer activityTypeId) {
		return mapper.toDomain(jpaRepository.getReferenceById(activityTypeId));
	}

	@Override
	@Cacheable
	public BusinessPartnerActivityType getByCode(BusinessPartnerActivityTypeCode code) {
		return mapper.toDomain(jpaRepository.findByCode(code).orElseThrow());
	}
}