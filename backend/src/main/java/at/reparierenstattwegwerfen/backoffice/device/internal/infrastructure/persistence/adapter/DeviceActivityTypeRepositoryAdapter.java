package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityType;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityTypeCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityTypeRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper.DeviceActivityPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository.SpringDataDeviceActivityTypeRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.ReferenceDataCache;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Repository
@CacheConfig(cacheNames = "deviceActivityTypeRepository", keyGenerator = ReferenceDataCache.KEY_GENERATOR)
@RequiredArgsConstructor
public class DeviceActivityTypeRepositoryAdapter implements DeviceActivityTypeRepository {

	private final SpringDataDeviceActivityTypeRepository jpaRepository;
	private final DeviceActivityPersistenceMapper mapper;

	@Override
	@Cacheable
	public DeviceActivityType getById(Integer deviceActivityTypeId) {
		return mapper.toDomain(jpaRepository.getReferenceById(deviceActivityTypeId));
	}

	@Override
	@Cacheable
	public DeviceActivityType getByCode(DeviceActivityTypeCode code) {
		return mapper.toDomain(jpaRepository.findByCode(code).orElseThrow());
	}
}