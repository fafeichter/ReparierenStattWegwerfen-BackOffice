package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountry;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountryRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.mapper.BusinessPartnerAddressCountryPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.persistence.repository.SpringDataBusinessPartnerAddressCountryRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.ReferenceDataCache;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Repository
@CacheConfig(cacheNames = "businessPartnerAddressCountryRepository", keyGenerator = ReferenceDataCache.KEY_GENERATOR)
@RequiredArgsConstructor
public class BusinessPartnerAddressCountryRepositoryAdapter implements BusinessPartnerAddressCountryRepository {

	private final SpringDataBusinessPartnerAddressCountryRepository jpaRepository;
	private final BusinessPartnerAddressCountryPersistenceMapper mapper;

	@Override
	@Cacheable
	public List<BusinessPartnerAddressCountry> getAll() {
		return jpaRepository.findAllBusinessPartnerAddressCountries()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	@Cacheable
	public BusinessPartnerAddressCountry getById(Integer countryId) {
		return mapper.toDomain(jpaRepository.getReferenceById(countryId));
	}

	@Override
	@Cacheable
	public BusinessPartnerAddressCountry getByCode(String countryCode) {
		return mapper.toDomain(jpaRepository.getByCode(countryCode));
	}
}