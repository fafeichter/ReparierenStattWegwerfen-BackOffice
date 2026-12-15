package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.earnings;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceEarningsUseCase {

	Double getDeviceEarnings(Integer deviceId);
}