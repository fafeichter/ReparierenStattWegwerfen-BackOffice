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

	DeviceActivityType toDomain(DeviceActivityTypeEntity entity);

	DeviceActivityTypeEntity toEntity(DeviceActivityType domain);

	DeviceActivity toDomain(DeviceActivityEntity entity);

	DeviceActivityEntity toEntity(DeviceActivity domain);

	default DeviceId toDeviceId(Integer deviceId) {
		return DeviceId.ofNullable(deviceId);
	}

	default Integer deviceIdToInteger(DeviceId deviceId) {
		return DeviceId.valueOrNull(deviceId);
	}
}