package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.activity;

import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceActivityUseCase {

	List<DeviceActivityItem> getActivitiesForDevice(Integer deviceId);

	List<DeviceLastActivityItem> getLastActivities(Pageable page);

	DeviceActivityItem getActivity(Integer deviceActivityId);

	DeviceLastActivityItem getLastActivity(Integer deviceActivityId);
}