package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper.DevicePersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository.SpringDataDeviceStatusRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.ReferenceDataCache;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Repository
@CacheConfig(cacheNames = "deviceStatusRepository", keyGenerator = ReferenceDataCache.KEY_GENERATOR)
@RequiredArgsConstructor
public class DeviceStatusRepositoryAdapter implements DeviceStatusRepository {

	private final SpringDataDeviceStatusRepository jpaRepository;
	private final DevicePersistenceMapper mapper;

	@Override
	@Cacheable
	public DeviceStatus getById(Integer deviceStatusId) {
		return mapper.toDomain(jpaRepository.getReferenceById(deviceStatusId));
	}

	@Override
	@Cacheable
	public DeviceStatus getByCode(DeviceStatusCode code) {
		return mapper.toDomain(jpaRepository.findByCode(code).orElseThrow());
	}

	@Override
	@Cacheable
	public List<DeviceStatus> findAllNonSystem() {
		return jpaRepository.getAllNonSystemStatus()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}
}