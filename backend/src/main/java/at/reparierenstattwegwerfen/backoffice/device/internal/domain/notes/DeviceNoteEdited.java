package at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 31.10.2026
 */
@Getter
public class DeviceNoteEdited extends AbstractDeviceActivityEvent {

	private final Integer noteId;
	private final String noteNewText;

	@Builder
	public DeviceNoteEdited(Actor actor, Integer deviceId, Integer noteId, String noteNewText) {
		super(deviceId, actor);
		this.noteId = noteId;
		this.noteNewText = noteNewText;
	}
}