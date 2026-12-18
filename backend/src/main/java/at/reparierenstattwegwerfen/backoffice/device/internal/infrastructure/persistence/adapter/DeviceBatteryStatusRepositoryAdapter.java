package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper.DevicePersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository.SpringDataDeviceBatteryStatusRepository;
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
@CacheConfig(cacheNames = "deviceBatteryStatusRepository", keyGenerator = ReferenceDataCache.KEY_GENERATOR)
@RequiredArgsConstructor
public class DeviceBatteryStatusRepositoryAdapter implements DeviceBatteryStatusRepository {

	private final SpringDataDeviceBatteryStatusRepository jpaRepository;
	private final DevicePersistenceMapper mapper;

	@Override
	@Cacheable
	public DeviceBatteryStatus getById(Integer deviceBatteryStatusId) {
		return mapper.toDomain(jpaRepository.getReferenceById(deviceBatteryStatusId));
	}

	@Override
	@Cacheable
	public DeviceBatteryStatus getByCode(DeviceBatteryStatusCode code) {
		return mapper.toDomain(jpaRepository.findByCode(code).orElseThrow());
	}

	@Override
	@Cacheable
	public List<DeviceBatteryStatus> findAll() {
		return jpaRepository.getAllBatteryStatus()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}
}