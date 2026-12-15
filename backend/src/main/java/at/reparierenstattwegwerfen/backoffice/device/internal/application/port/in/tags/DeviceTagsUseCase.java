package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.tags;

import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceTagsUseCase {

	void addTagToDevice(Integer deviceId, Integer newDeviceTagId, UserDetails actor);

	void removeTagFromDevice(Integer deviceId, Integer oldDeviceTagId, UserDetails actor);

	List<NamedIdRef> getRemainingTagsForDevice(Integer deviceId);
}