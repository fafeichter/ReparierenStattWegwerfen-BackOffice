package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.DeviceNote;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceNoteEntity;
import org.mapstruct.Mapper;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Mapper
public interface DeviceNotePersistenceMapper {

	default DeviceNote toDomain(DeviceNoteEntity entity) {
		if (entity == null) {
			return null;
		}
		return DeviceNote.reconstitute()
			.id(entity.getId())
			.deviceId(entity.getDeviceId())
			.text(entity.getText())
			.date(entity.getDate())
			.build();
	}

	DeviceNoteEntity toEntity(DeviceNote domain);
}