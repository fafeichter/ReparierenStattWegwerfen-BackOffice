package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.notes;

import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceNoteUseCase {

	List<DeviceNoteItem> getNotesForDevice(Integer deviceId);

	void addNote(Integer deviceId, String text, UserDetails actor);

	void editNote(Integer deviceId, Integer deviceNoteId, String noteNewText, UserDetails actor);

	void deleteNote(Integer deviceId, Integer oldDeviceNoteId, UserDetails actor);
}