package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.DeviceNote;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceNoteEntity;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceNotePersistenceMapperTests {

	private final DeviceNotePersistenceMapper mapper = new DeviceNotePersistenceMapperImpl();

	private static DeviceNoteEntity noteEntity() {
		DeviceNoteEntity entity = new DeviceNoteEntity();
		entity.setId(4);
		entity.setVersion(2);
		entity.setDeviceId(9);
		entity.setText("Charger missing");
		entity.setDate(LocalDateTime.of(2026, 12, 2, 12, 0));
		return entity;
	}

	@Test
	void mapsNoteEntityIntoTheDomainModelAndRestoresTheVersion() {
		DeviceNote note = mapper.toDomain(noteEntity());

		assertThat(note.getId()).isEqualTo(4);
		assertThat(note.getVersion()).isEqualTo(2);
		assertThat(note.getDeviceId()).isEqualTo(DeviceId.of(9));
		assertThat(note.getText()).isEqualTo("Charger missing");
		assertThat(note.getDate()).isEqualTo(LocalDateTime.of(2026, 12, 2, 12, 0));
	}

	@Test
	void roundTripKeepsEveryColumn() {
		DeviceNoteEntity entity = noteEntity();

		assertThat(mapper.toEntity(mapper.toDomain(entity))).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(entity);
	}

	@Test
	void nullsAreMappedToNull() {
		assertThat(mapper.toDomain(null)).isNull();
		assertThat(mapper.toEntity(null)).isNull();
		assertThat(mapper.deviceIdToInteger(null)).isNull();
	}
}