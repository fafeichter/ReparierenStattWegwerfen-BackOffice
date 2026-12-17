package at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 20.09.2026
 */
@Getter
public class DeviceNoteAdded extends AbstractDeviceActivityEvent {

	private final Integer newNoteId;

	@Builder
	public DeviceNoteAdded(Actor actor, Integer deviceId, Integer newNoteId) {
		super(deviceId, actor);
		this.newNoteId = newNoteId;
	}
}