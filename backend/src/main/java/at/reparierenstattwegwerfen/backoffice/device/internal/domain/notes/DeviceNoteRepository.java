package at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
public interface DeviceNoteRepository {

	DeviceNote getDeviceNoteById(Integer deviceNoteId);

	DeviceNote saveDeviceNote(DeviceNote note);

	void deleteDeviceNoteById(Integer deviceNoteId);

	List<DeviceNote> getDeviceNotesForDevice(Integer deviceId);
}