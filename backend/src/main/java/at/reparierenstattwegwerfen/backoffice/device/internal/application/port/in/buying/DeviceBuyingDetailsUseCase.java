package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.buying;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceBuyingDetailsUseCase {

	DeviceBuyingDetails getDeviceBuyingDetails(Integer deviceId);
}