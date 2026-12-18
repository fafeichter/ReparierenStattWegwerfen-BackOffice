package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGrade;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper.DevicePersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository.SpringDataDeviceGradeRepository;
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
@CacheConfig(cacheNames = "deviceGradeRepository", keyGenerator = ReferenceDataCache.KEY_GENERATOR)
@RequiredArgsConstructor
public class DeviceGradeRepositoryAdapter implements DeviceGradeRepository {

	private final SpringDataDeviceGradeRepository jpaRepository;
	private final DevicePersistenceMapper mapper;

	@Override
	@Cacheable
	public DeviceGrade getById(Integer deviceGradeId) {
		return mapper.toDomain(jpaRepository.getReferenceById(deviceGradeId));
	}

	@Override
	@Cacheable
	public List<DeviceGrade> findAll() {
		return jpaRepository.getAllDeviceGrades()
			.stream()
			.map(mapper::toDomain)
			.toList();
	}
}