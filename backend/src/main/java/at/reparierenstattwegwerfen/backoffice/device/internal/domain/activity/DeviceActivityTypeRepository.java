package at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
public interface DeviceActivityTypeRepository {

	DeviceActivityType getDeviceActivityById(Integer deviceActivityId);
}