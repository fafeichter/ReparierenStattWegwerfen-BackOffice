package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivity;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper.DeviceActivityPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository.SpringDataDeviceActivityRepository;
import lombok.RequiredArgsConstructor;
import at.reparierenstattwegwerfen.backoffice.springsupport.PageMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Repository
@RequiredArgsConstructor
public class DeviceActivityRepositoryAdapter implements DeviceActivityRepository {

	private final SpringDataDeviceActivityRepository jpaRepository;
	private final DeviceActivityPersistenceMapper mapper;

	@Override
	public Integer save(DeviceActivity activity) {
		var entity = mapper.toEntity(activity);
		return jpaRepository.save(entity).getId();
	}

	@Override
	public DeviceActivity getById(Integer deviceActivityId) {
		return mapper.toDomain(jpaRepository.getReferenceById(deviceActivityId));
	}

	@Override
	public List<DeviceActivity> findByDevice(Integer deviceId) {
		return jpaRepository.getDeviceById(deviceId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public LocalDateTime findLastActivityDate(Integer deviceId) {
		return jpaRepository.getLastActivityDateForDevice(deviceId);
	}

	@Override
	public List<DeviceActivity> findLatest(PageQuery page) {
		return jpaRepository.getLastActivities(PageMapper.toPageable(page))
			.stream()
			.map(mapper::toDomain)
			.toList();
	}
}