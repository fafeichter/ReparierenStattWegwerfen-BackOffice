package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivity;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityType;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityTypeCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceActivityEntity;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceActivityTypeEntity;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceActivityPersistenceMapperTests {

	private final DeviceActivityPersistenceMapper mapper = new DeviceActivityPersistenceMapperImpl();

	private static DeviceActivityTypeEntity typeEntity() {
		DeviceActivityTypeEntity type = new DeviceActivityTypeEntity();
		type.setId(2);
		type.setName("Status changed");
		type.setCode(DeviceActivityTypeCode.STATUS_CHANGED);
		return type;
	}

	private static DeviceActivityEntity activityEntity() {
		DeviceActivityEntity entity = new DeviceActivityEntity();
		entity.setId(5);
		entity.setName("Status changed to sold");
		entity.setActor("tester");
		entity.setDeviceId(9);
		entity.setActivityType(typeEntity());
		entity.setDate(LocalDateTime.of(2026, 12, 1, 8, 15));
		return entity;
	}

	@Test
	void mapsActivityEntityIntoTheDomainModel() {
		DeviceActivity activity = mapper.toDomain(activityEntity());

		assertThat(activity.getId()).isEqualTo(5);
		assertThat(activity.getName()).isEqualTo("Status changed to sold");
		assertThat(activity.getActor()).isEqualTo("tester");
		assertThat(activity.getDeviceId()).isEqualTo(DeviceId.of(9));
		assertThat(activity.getActivityType().getCode()).isEqualTo(DeviceActivityTypeCode.STATUS_CHANGED);
		assertThat(activity.getDate()).isEqualTo(LocalDateTime.of(2026, 12, 1, 8, 15));
	}

	@Test
	void activityRoundTripKeepsEveryColumn() {
		DeviceActivityEntity entity = activityEntity();

		assertThat(mapper.toEntity(mapper.toDomain(entity))).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(entity);
	}

	@Test
	void activityTypeRoundTripKeepsEveryColumn() {
		DeviceActivityTypeEntity entity = typeEntity();

		assertThat(mapper.toEntity(mapper.toDomain(entity))).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(entity);
	}

	@Test
	void nullsAreMappedToNull() {
		assertThat(mapper.toDomain((DeviceActivityEntity) null)).isNull();
		assertThat(mapper.toDomain((DeviceActivityTypeEntity) null)).isNull();
		assertThat(mapper.toEntity((DeviceActivity) null)).isNull();
		assertThat(mapper.toEntity((DeviceActivityType) null)).isNull();
		assertThat(mapper.deviceIdToInteger(null)).isNull();
		assertThat(mapper.deviceIdToInteger(DeviceId.of(3))).isEqualTo(3);
	}
}