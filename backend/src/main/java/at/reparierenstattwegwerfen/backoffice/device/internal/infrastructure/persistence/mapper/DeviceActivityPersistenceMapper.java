package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivity;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityType;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceActivityEntity;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceActivityTypeEntity;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import org.mapstruct.Mapper;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Mapper
public interface DeviceActivityPersistenceMapper {

	default DeviceActivityType toDomain(DeviceActivityTypeEntity entity) {
		if (entity == null) {
			return null;
		}

		return DeviceActivityType.reconstitute()
			.id(entity.getId())
			.name(entity.getName())
			.code(entity.getCode())
			.build();
	}

	DeviceActivityTypeEntity toEntity(DeviceActivityType domain);

	default DeviceActivity toDomain(DeviceActivityEntity entity) {
		if (entity == null) {
			return null;
		}

		return DeviceActivity.reconstitute()
			.id(entity.getId())
			.name(entity.getName())
			.actor(entity.getActor())
			.deviceId(DeviceId.ofNullable(entity.getDeviceId()))
			.activityType(toDomain(entity.getActivityType()))
			.date(entity.getDate())
			.build();
	}

	DeviceActivityEntity toEntity(DeviceActivity domain);

	default Integer deviceIdToInteger(DeviceId deviceId) {
		return DeviceId.valueOrNull(deviceId);
	}
}