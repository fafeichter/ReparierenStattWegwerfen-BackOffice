package at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
public interface DeviceActivityRepository {

	Integer save(DeviceActivity activity);

	DeviceActivity getById(Integer deviceActivityId);

	List<DeviceActivity> findByDevice(Integer deviceId);

	LocalDateTime findLastActivityDate(Integer deviceId);

	List<DeviceActivity> findLatest(PageQuery page);
}