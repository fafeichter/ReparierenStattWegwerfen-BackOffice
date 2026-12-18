package at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class DeviceNoteTests {

	private static final Actor ACTOR = Actor.of("tester");

	private static DeviceNote savedNote() {
		return DeviceNote.reconstitute()
			.id(3)
			.deviceId(new DeviceId(7))
			.text("old text")
			.date(LocalDateTime.of(2026, 1, 2, 3, 4))
			.build();
	}

	@Test
	void addCreatesUnsavedNoteWithTimestampAndNameEqualToText() {
		DeviceNote note = DeviceNote.add(new DeviceId(7), "Display scratched", ACTOR);

		assertThat(note.getId()).isNull();
		assertThat(note.getDeviceId()).isEqualTo(new DeviceId(7));
		assertThat(note.getText()).isEqualTo("Display scratched");
		assertThat(note.getName()).isEqualTo("Display scratched");
		assertThat(note.getDate()).isNotNull();
	}

	@Test
	void addRecordsNoteAddedEventWithThePersistedId() {
		DeviceNote note = DeviceNote.add(new DeviceId(7), "Display scratched", ACTOR);

		assertThat(note.pullDomainEvents(31))
			.singleElement()
			.isInstanceOfSatisfying(DeviceNoteAdded.class, event -> {
				assertThat(event.getNewNoteId()).isEqualTo(31);
				assertThat(event.getDeviceId()).isEqualTo(7);
				assertThat(event.getActor()).isSameAs(ACTOR);
			});
	}

	@Test
	void editReplacesTextAndRecordsEvent() {
		DeviceNote note = savedNote();

		note.edit("new text", ACTOR);

		assertThat(note.getText()).isEqualTo("new text");
		assertThat(note.pullDomainEvents())
			.singleElement()
			.isInstanceOfSatisfying(DeviceNoteEdited.class, event -> {
				assertThat(event.getNoteId()).isEqualTo(3);
				assertThat(event.getNoteNewText()).isEqualTo("new text");
				assertThat(event.getDeviceId()).isEqualTo(7);
			});
	}

	@Test
	void deleteRecordsTheDeletedTextAndKeepsTheNoteUntouched() {
		DeviceNote note = savedNote();

		note.delete(ACTOR);

		assertThat(note.getText()).isEqualTo("old text");
		assertThat(note.pullDomainEvents())
			.singleElement()
			.isInstanceOfSatisfying(DeviceNoteDeleted.class, event -> {
				assertThat(event.getOldNoteId()).isEqualTo(3);
				assertThat(event.getOldNoteText()).isEqualTo("old text");
				assertThat(event.getActor()).isSameAs(ACTOR);
			});
	}
}