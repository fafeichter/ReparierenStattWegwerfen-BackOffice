package at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.AggregateRoot;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Getter
@Builder(builderMethodName = "reconstitute")
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class DeviceNote extends AggregateRoot implements NamedId {

	private final Integer id;
	private final DeviceId deviceId;
	private final LocalDateTime date;
	private String text;

	public static DeviceNote add(DeviceId deviceId, String text, Actor actor) {
		DeviceNote note = new DeviceNote(null, deviceId, LocalDateTime.now(), text);
		note.recordLazily(noteId -> DeviceNoteAdded.builder()
			.actor(actor)
			.deviceId(deviceId.value())
			.newNoteId(noteId)
			.build());
		return note;
	}

	public void edit(String newText, Actor actor) {
		text = newText;
		record(DeviceNoteEdited.builder()
			.actor(actor)
			.deviceId(deviceId.value())
			.noteId(id)
			.noteNewText(newText)
			.build());
	}

	public void delete(Actor actor) {
		record(DeviceNoteDeleted.builder()
			.actor(actor)
			.deviceId(deviceId.value())
			.oldNoteId(id)
			.oldNoteText(text)
			.build());
	}

	@Override
	public String getName() {
		return text;
	}
}