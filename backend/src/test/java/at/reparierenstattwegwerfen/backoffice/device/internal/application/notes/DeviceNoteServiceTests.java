package at.reparierenstattwegwerfen.backoffice.device.internal.application.notes;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.*;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceNoteServiceTests {

	private static final Actor ACTOR = Actor.of("tester");
	private static final LocalDateTime DATE = LocalDateTime.of(2026, 12, 2, 12, 0);

	private final DeviceNoteRepository noteRepository = mock(DeviceNoteRepository.class);
	private final ApplicationEventPublisher applicationEventPublisher = mock(ApplicationEventPublisher.class);
	private final DeviceNoteService service = new DeviceNoteService(noteRepository,
		new DomainEventPublisher(applicationEventPublisher));

	private static DeviceNote note(int id, String text) {
		return DeviceNote.reconstitute().id(id).deviceId(DeviceId.of(7)).date(DATE).text(text).build();
	}

	private List<Object> publishedEvents() {
		ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
		verify(applicationEventPublisher, atLeast(0)).publishEvent(captor.capture());
		return captor.getAllValues();
	}

	@Test
	void listsTheNotesOfTheDevice() {
		when(noteRepository.findAllByDeviceId(DeviceId.of(7))).thenReturn(List.of(note(1, "First"), note(2, "Second")));

		assertThat(service.getNotesForDevice(7)).containsExactly(
			DeviceNoteSummary.builder().noteId(1).text("First").date(DATE).build(),
			DeviceNoteSummary.builder().noteId(2).text("Second").date(DATE).build());
	}

	@Test
	void returnsASingleNote() {
		when(noteRepository.getById(4)).thenReturn(note(4, "Charger missing"));

		assertThat(service.getNote(4))
			.isEqualTo(DeviceNoteSummary.builder().noteId(4).text("Charger missing").date(DATE).build());
	}

	@Test
	void addsANoteAndPublishesTheEventWithThePersistedId() {
		when(noteRepository.save(any(DeviceNote.class))).thenReturn(note(4, "Charger missing"));

		service.addNote(7, "Charger missing", ACTOR);

		ArgumentCaptor<DeviceNote> saved = ArgumentCaptor.forClass(DeviceNote.class);
		verify(noteRepository).save(saved.capture());
		assertThat(saved.getValue().getText()).isEqualTo("Charger missing");
		assertThat(saved.getValue().getDeviceId()).isEqualTo(DeviceId.of(7));
		assertThat(publishedEvents()).singleElement().isInstanceOf(DeviceNoteAdded.class);
	}

	@Test
	void editsANoteSavesItAndPublishesTheEvent() {
		DeviceNote existing = note(4, "Charger missing");
		when(noteRepository.getById(4)).thenReturn(existing);

		service.editNote(7, 4, "Charger found", ACTOR);

		assertThat(existing.getText()).isEqualTo("Charger found");
		verify(noteRepository).save(existing);
		assertThat(publishedEvents()).singleElement().isInstanceOf(DeviceNoteEdited.class);
	}

	@Test
	void deletesANoteAndPublishesTheEvent() {
		when(noteRepository.getById(4)).thenReturn(note(4, "Charger missing"));

		service.deleteNote(7, 4, ACTOR);

		verify(noteRepository).deleteById(4);
		assertThat(publishedEvents()).singleElement().isInstanceOf(DeviceNoteDeleted.class);
	}
}