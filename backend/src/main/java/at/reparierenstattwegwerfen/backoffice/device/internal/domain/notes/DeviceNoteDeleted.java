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
public class DeviceNoteDeleted extends AbstractDeviceActivityEvent {

	private final Integer oldNoteId;
	private final String oldNoteText;

	@Builder
	public DeviceNoteDeleted(Actor actor, Integer deviceId, Integer oldNoteId, String oldNoteText) {
		super(deviceId, actor);
		this.oldNoteId = oldNoteId;
		this.oldNoteText = oldNoteText;
	}
}