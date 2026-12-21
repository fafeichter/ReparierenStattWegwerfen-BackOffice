package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTag;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceTagEntity;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceTagPersistenceMapperTests {

	private final DeviceTagPersistenceMapper mapper = new DeviceTagPersistenceMapperImpl();

	@Test
	void roundTripKeepsEveryColumn() {
		DeviceTagEntity entity = new DeviceTagEntity();
		entity.setId(3);
		entity.setName("Fragile");
		entity.setSortOrder(30);

		DeviceTag tag = mapper.toDomain(entity);

		assertThat(tag.getId()).isEqualTo(3);
		assertThat(tag.getName()).isEqualTo("Fragile");
		assertThat(tag.getSortOrder()).isEqualTo(30);
		assertThat(mapper.toEntity(tag)).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(entity);
	}

	@Test
	void nullsAreMappedToNull() {
		assertThat(mapper.toDomain(null)).isNull();
		assertThat(mapper.toEntity(null)).isNull();
	}
}