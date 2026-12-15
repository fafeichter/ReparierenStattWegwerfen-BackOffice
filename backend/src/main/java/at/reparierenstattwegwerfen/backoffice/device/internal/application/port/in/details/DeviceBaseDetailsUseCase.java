package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.details;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceBaseDetailsUseCase {

	DeviceBaseDetails getDeviceBaseDetails(Integer deviceId);

	List<Integer> getDeviceIdsWithUrl(String deviceUrl);
}