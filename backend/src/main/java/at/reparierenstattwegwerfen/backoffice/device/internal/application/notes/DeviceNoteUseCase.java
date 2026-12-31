package at.reparierenstattwegwerfen.backoffice.device.internal.application.notes;


import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceNoteUseCase {

	List<DeviceNoteSummary> getNotesForDevice(Integer deviceId);

	DeviceNoteSummary getNote(Integer deviceNoteId);

	void addNote(Integer deviceId, String text, Actor actor);

	void editNote(Integer deviceId, Integer deviceNoteId, String noteNewText, Actor actor);

	void deleteNote(Integer deviceId, Integer oldDeviceNoteId, Actor actor);
}