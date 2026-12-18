package at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
public interface DeviceActivityRepository {

	Integer save(DeviceActivity activity);

	DeviceActivity getById(Integer deviceActivityId);

	List<DeviceActivity> findByDevice(DeviceId deviceId);

	Map<DeviceId, LocalDateTime> findLastActivityDates(Collection<DeviceId> deviceIds);

	List<DeviceActivity> findLatest(PageQuery page);
}