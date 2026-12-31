package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.notes.DeviceNoteUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.DeviceNoteAdded;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.DeviceNoteDeleted;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.DeviceNoteEdited;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceNoteResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceItemsRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 31.12.2026
 */
@Component
@RequiredArgsConstructor
public class DeviceNoteWebSocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceNoteUseCase deviceNoteUseCase;
	private final DeviceItemsRestMapper mapper;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceNoteAdded event) {
		sendNote(event.getDeviceId(), event.getNewNoteId());
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceNoteEdited event) {
		sendNote(event.getDeviceId(), event.getNoteId());
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceNoteDeleted event) {
		template.convertAndSend("/topic/devices/" + event.getDeviceId() + "/notes!", event.getOldNoteId());
	}

	private void sendNote(Integer deviceId, Integer noteId) {
		DeviceNoteResponse note = mapper.toNoteResponse(deviceNoteUseCase.getNote(noteId));

		template.convertAndSend("/topic/devices/" + deviceId + "/notes", note);
	}
}