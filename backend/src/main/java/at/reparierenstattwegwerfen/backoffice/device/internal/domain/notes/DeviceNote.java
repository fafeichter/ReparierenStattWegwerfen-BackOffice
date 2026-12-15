package at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.AggregateRoot;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Getter
public class DeviceNote extends AggregateRoot implements NamedId {

	private final Integer id;
	private final Integer deviceId;
	private String text;
	private final LocalDateTime date;

	@Builder(builderMethodName = "reconstitute")
	private DeviceNote(Integer id, Integer deviceId, String text, LocalDateTime date) {
		this.id = id;
		this.deviceId = deviceId;
		this.text = text;
		this.date = date;
	}

	public static DeviceNote add(Integer deviceId, String text, Actor actor) {
		DeviceNote note = new DeviceNote(null, deviceId, text, LocalDateTime.now());
		note.recordLazily(noteId -> DeviceNoteAdded.builder()
			.actor(actor)
			.deviceId(deviceId)
			.newNoteId(noteId)
			.build());
		return note;
	}

	public void edit(String newText, Actor actor) {
		text = newText;
		record(DeviceNoteEdited.builder()
			.actor(actor)
			.deviceId(deviceId)
			.noteId(id)
			.noteNewText(newText)
			.build());
	}

	public void delete(Actor actor) {
		record(DeviceNoteDeleted.builder()
			.actor(actor)
			.deviceId(deviceId)
			.oldNoteId(id)
			.oldNoteText(text)
			.build());
	}

	@Override
	public String getName() {
		return text;
	}
}