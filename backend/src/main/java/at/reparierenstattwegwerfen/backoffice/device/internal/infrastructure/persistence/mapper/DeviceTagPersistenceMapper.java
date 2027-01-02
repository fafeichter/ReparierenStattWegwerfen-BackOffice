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

	DeviceTag toDomain(DeviceTagEntity entity);

	DeviceTagEntity toEntity(DeviceTag domain);
}