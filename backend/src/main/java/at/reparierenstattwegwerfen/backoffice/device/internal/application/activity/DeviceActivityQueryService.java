package at.reparierenstattwegwerfen.backoffice.device.internal.application.activity;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.activity.DeviceActivitySummary;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.activity.DeviceActivityUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.activity.DeviceLastActivitySummary;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivity;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceActivityQueryService implements DeviceActivityUseCase {

	private final DeviceActivityRepository deviceActivityRepository;

	@Transactional(readOnly = true)
	@Override
	public List<DeviceActivitySummary> getActivitiesForDevice(Integer deviceId) {
		return deviceActivityRepository.findByDevice(deviceId)
			.stream()
			.map(this::toSummary)
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public DeviceActivitySummary getActivity(Integer deviceActivityId) {
		return toSummary(deviceActivityRepository.getById(deviceActivityId));
	}

	@Transactional(readOnly = true)
	@Override
	public List<DeviceLastActivitySummary> getLastActivities(PageQuery page) {
		return deviceActivityRepository.findLatest(page)
			.stream()
			.map(this::toLastActivitySummary)
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public DeviceLastActivitySummary getLastActivity(Integer deviceActivityId) {
		return toLastActivitySummary(deviceActivityRepository.getById(deviceActivityId));
	}

	private DeviceActivitySummary toSummary(DeviceActivity activity) {
		return DeviceActivitySummary.builder()
			.deviceActivityId(activity.getId())
			.deviceId(activity.getDeviceId())
			.action(activity.getActivityType().getName())
			.value(activity.getName())
			.actor(activity.getActor())
			.date(activity.getDate())
			.build();
	}

	private DeviceLastActivitySummary toLastActivitySummary(DeviceActivity activity) {
		return DeviceLastActivitySummary.builder()
			.deviceId(activity.getDeviceId())
			.action(activity.getActivityType().getName())
			.actor(activity.getActor())
			.date(activity.getDate())
			.build();
	}
}