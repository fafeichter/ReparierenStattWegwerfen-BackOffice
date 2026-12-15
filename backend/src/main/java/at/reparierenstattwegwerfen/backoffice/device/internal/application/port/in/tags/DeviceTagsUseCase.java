package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.tags;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceTagsUseCase {

	void addTagToDevice(Integer deviceId, Integer newDeviceTagId, Actor actor);

	void removeTagFromDevice(Integer deviceId, Integer oldDeviceTagId, Actor actor);

	List<NamedIdRef> getRemainingTagsForDevice(Integer deviceId);
}