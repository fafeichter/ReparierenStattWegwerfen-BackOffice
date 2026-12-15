package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.activity;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceActivityUseCase {

	List<DeviceActivitySummary> getActivitiesForDevice(Integer deviceId);

	List<DeviceLastActivitySummary> getLastActivities(PageQuery page);

	DeviceActivitySummary getActivity(Integer deviceActivityId);

	DeviceLastActivitySummary getLastActivity(Integer deviceActivityId);
}