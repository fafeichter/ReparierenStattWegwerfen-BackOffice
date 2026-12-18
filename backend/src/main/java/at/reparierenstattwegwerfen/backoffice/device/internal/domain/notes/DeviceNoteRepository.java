package at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
public interface DeviceNoteRepository {

	DeviceNote getById(Integer noteId);

	DeviceNote save(DeviceNote note);

	void deleteById(Integer noteId);

	List<DeviceNote> findAllByDeviceId(DeviceId deviceId);
}