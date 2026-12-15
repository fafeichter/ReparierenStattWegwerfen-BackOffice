package at.reparierenstattwegwerfen.backoffice.device.internal.application.notes;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.notes.DeviceNoteItem;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.notes.DeviceNoteUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceNoteService implements DeviceNoteUseCase {

	private final DeviceNoteRepository deviceNoteRepository;
	private final ApplicationEventPublisher events;

	@Transactional(readOnly = true)
	@Override
	public List<DeviceNoteItem> getNotesForDevice(Integer deviceId) {
		return deviceNoteRepository.getDeviceNotesForDevice(deviceId)
			.stream()
			.map(note -> DeviceNoteItem.builder().noteId(note.getId()).text(note.getText()).date(note.getDate()).build())
			.toList();
	}

	@Transactional
	@Override
	public void addNote(Integer deviceId, String text, UserDetails actor) {
		DeviceNote note = new DeviceNote();
		note.setDeviceId(deviceId);
		note.setText(text);
		note.setDate(LocalDateTime.now());

		Integer newNoteId = deviceNoteRepository.saveDeviceNote(note).getId();

		DeviceNoteAdded noteAddedEvent = DeviceNoteAdded.builder()
			.source(this)
			.actor(actor)
			.deviceId(deviceId)
			.newNoteId(newNoteId)
			.build();
		events.publishEvent(noteAddedEvent);
	}

	@Transactional
	@Override
	public void editNote(Integer deviceId, Integer deviceNoteId, String noteNewText, UserDetails actor) {
		DeviceNote note = deviceNoteRepository.getDeviceNoteById(deviceNoteId);
		note.setText(noteNewText);
		deviceNoteRepository.saveDeviceNote(note);

		DeviceNoteEdited noteEditedEvent = DeviceNoteEdited.builder()
			.source(this)
			.actor(actor)
			.deviceId(deviceId)
			.noteId(deviceNoteId)
			.noteNewText(noteNewText)
			.build();
		events.publishEvent(noteEditedEvent);
	}

	@Transactional
	@Override
	public void deleteNote(Integer deviceId, Integer oldDeviceNoteId, UserDetails actor) {
		String oldDeviceNoteText = deviceNoteRepository.getDeviceNoteById(oldDeviceNoteId).getName();
		deviceNoteRepository.deleteDeviceNoteById(oldDeviceNoteId);

		DeviceNoteDeleted noteDeletedEvent = DeviceNoteDeleted.builder()
			.source(this)
			.actor(actor)
			.deviceId(deviceId)
			.oldNoteId(oldDeviceNoteId)
			.oldNoteText(oldDeviceNoteText)
			.build();
		events.publishEvent(noteDeletedEvent);
	}
}