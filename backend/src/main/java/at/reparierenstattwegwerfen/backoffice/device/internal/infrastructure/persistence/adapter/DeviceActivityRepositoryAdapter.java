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
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
	public Map<Integer, LocalDateTime> findLastActivityDates(Collection<Integer> deviceIds) {
		Map<Integer, LocalDateTime> lastActivityDates = new HashMap<>();
		if (deviceIds.isEmpty()) {
			return lastActivityDates;
		}
		for (Object[] row : jpaRepository.getLastActivityDatesForDevices(deviceIds)) {
			lastActivityDates.put((Integer) row[0], (LocalDateTime) row[1]);
		}
		return lastActivityDates;
	}

	@Override
	public List<DeviceActivity> findLatest(PageQuery page) {
		return jpaRepository.getLastActivities(PageMapper.toPageable(page))
			.stream()
			.map(mapper::toDomain)
			.toList();
	}
}