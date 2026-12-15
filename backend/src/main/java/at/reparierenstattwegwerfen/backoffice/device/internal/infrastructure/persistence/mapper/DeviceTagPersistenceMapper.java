package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTag;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceTagEntity;
import org.mapstruct.Mapper;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Mapper
public interface DeviceTagPersistenceMapper {

	default DeviceTag toDomain(DeviceTagEntity entity) {
		if (entity == null) {
			return null;
		}

		return DeviceTag.reconstitute()
			.id(entity.getId())
			.name(entity.getName())
			.sortOrder(entity.getSortOrder())
			.build();
	}

	DeviceTagEntity toEntity(DeviceTag domain);
}