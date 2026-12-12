package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.adapter;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivity;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper.DeviceActivityPersistenceMapper;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.repository.SpringDataDeviceActivityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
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
	public Integer saveDeviceActivity(DeviceActivity activity) {
		var entity = mapper.toEntity(activity);
		return jpaRepository.save(entity).getId();
	}

	@Override
	public DeviceActivity getDeviceActivityById(Integer deviceActivityId) {
		return mapper.toDomain(jpaRepository.getReferenceById(deviceActivityId));
	}

	@Override
	public List<DeviceActivity> getDeviceActivitiesForDevice(Integer deviceId) {
		return jpaRepository.getDeviceById(deviceId)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}

	@Override
	public LocalDateTime getLastActivityDateForDevice(Integer deviceId) {
		return jpaRepository.getLastActivityDateForDevice(deviceId);
	}

	@Override
	public List<DeviceActivity> getLastActivities(Pageable page) {
		return jpaRepository.getLastActivities(page)
			.stream()
			.map(mapper::toDomain)
			.toList();
	}
}