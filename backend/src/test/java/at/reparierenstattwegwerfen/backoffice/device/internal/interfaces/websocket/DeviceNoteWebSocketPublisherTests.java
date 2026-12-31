package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.notes.DeviceNoteSummary;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.notes.DeviceNoteUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.DeviceNoteAdded;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.DeviceNoteDeleted;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.DeviceNoteEdited;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceNoteResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceItemsRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.LocalDateTime;

import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 31.12.2026
 */
class DeviceNoteWebSocketPublisherTests {

	private static final Actor ACTOR = Actor.of("tester");
	private static final LocalDateTime DATE = LocalDateTime.of(2026, 12, 2, 12, 0);

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceNoteUseCase noteUseCase = mock(DeviceNoteUseCase.class);
	private final DeviceItemsRestMapper mapper = mock(DeviceItemsRestMapper.class);
	private final DeviceNoteWebSocketPublisher publisher =
		new DeviceNoteWebSocketPublisher(template, noteUseCase, mapper);

	private DeviceNoteResponse givenNote() {
		DeviceNoteSummary summary = DeviceNoteSummary.builder().noteId(4).text("Charger missing").date(DATE).build();
		DeviceNoteResponse response = DeviceNoteResponse.builder().noteId(4).text("Charger missing").date(DATE).build();
		when(noteUseCase.getNote(4)).thenReturn(summary);
		when(mapper.toNoteResponse(summary)).thenReturn(response);
		return response;
	}

	@Test
	void pushesTheAddedNoteToTheNotesTopicOfTheDevice() {
		DeviceNoteResponse response = givenNote();

		publisher.on(DeviceNoteAdded.builder().actor(ACTOR).deviceId(7).newNoteId(4).build());

		verify(template).convertAndSend("/topic/devices/7/notes", response);
	}

	@Test
	void pushesTheEditedNoteToTheNotesTopicOfTheDevice() {
		DeviceNoteResponse response = givenNote();

		publisher.on(DeviceNoteEdited.builder().actor(ACTOR).deviceId(7).noteId(4).noteNewText("Charger missing").build());

		verify(template).convertAndSend("/topic/devices/7/notes", response);
	}

	@Test
	void announcesTheIdOfTheDeletedNote() {
		publisher.on(DeviceNoteDeleted.builder().actor(ACTOR).deviceId(7).oldNoteId(4).oldNoteText("Charger missing").build());

		verify(template).convertAndSend("/topic/devices/7/notes!", 4);
		verifyNoInteractions(noteUseCase);
	}
}