package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTag;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper.DeviceTagPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository.SpringDataDeviceTagRepository;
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
@CacheConfig(cacheNames = "deviceTagRepository", keyGenerator = ReferenceDataCache.KEY_GENERATOR)
@RequiredArgsConstructor
public class DeviceTagRepositoryAdapter implements DeviceTagRepository {

	private final SpringDataDeviceTagRepository jpaRepository;
	private final DeviceTagPersistenceMapper mapper;

	@Override
	@Cacheable
	public DeviceTag getById(Integer deviceTagId) {
		return mapper.toDomain(jpaRepository.getReferenceById(deviceTagId));
	}

	@Override
	public List<DeviceTag> findAllAddedToDevice(Integer deviceId) {
		return jpaRepository.getAddedTagsForDevice(deviceId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public List<DeviceTag> findAllRemainingForDevice(Integer deviceId, Integer modelSeriesId) {
		return jpaRepository.getRemainingTagsForDevice(deviceId, modelSeriesId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}
}