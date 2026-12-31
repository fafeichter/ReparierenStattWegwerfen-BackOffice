package at.reparierenstattwegwerfen.backoffice.device.internal.application.notes;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.DeviceNote;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.DeviceNoteRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceNoteService implements DeviceNoteUseCase {

	private final DeviceNoteRepository deviceNoteRepository;
	private final DomainEventPublisher eventPublisher;

	private static DeviceNoteSummary toSummary(DeviceNote note) {
		return DeviceNoteSummary.builder()
			.noteId(note.getId())
			.text(note.getText())
			.date(note.getDate())
			.build();
	}

	@Transactional(readOnly = true)
	@Override
	public List<DeviceNoteSummary> getNotesForDevice(Integer deviceId) {
		return deviceNoteRepository.findAllByDeviceId(DeviceId.of(deviceId))
			.stream()
			.map(DeviceNoteService::toSummary)
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public DeviceNoteSummary getNote(Integer deviceNoteId) {
		return toSummary(deviceNoteRepository.getById(deviceNoteId));
	}

	@Transactional
	@Override
	public void addNote(Integer deviceId, String text, Actor actor) {
		DeviceNote note = DeviceNote.add(DeviceId.of(deviceId), text, actor);

		Integer newNoteId = deviceNoteRepository.save(note).getId();

		eventPublisher.publishEventsOf(note, newNoteId);
	}

	@Transactional
	@Override
	public void editNote(Integer deviceId, Integer deviceNoteId, String noteNewText, Actor actor) {
		DeviceNote note = deviceNoteRepository.getById(deviceNoteId);
		note.edit(noteNewText, actor);

		deviceNoteRepository.save(note);
		eventPublisher.publishEventsOf(note);
	}

	@Transactional
	@Override
	public void deleteNote(Integer deviceId, Integer oldDeviceNoteId, Actor actor) {
		DeviceNote note = deviceNoteRepository.getById(oldDeviceNoteId);
		note.delete(actor);
		deviceNoteRepository.deleteById(oldDeviceNoteId);

		eventPublisher.publishEventsOf(note);
	}
}