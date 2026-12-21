package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePart;
import at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity.DeviceInstalledSparePartEntity;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceInstalledSparePartPersistenceMapperTests {

	private final DeviceInstalledSparePartPersistenceMapper mapper =
		new DeviceInstalledSparePartPersistenceMapperImpl();

	private static DeviceInstalledSparePartEntity entity() {
		DeviceInstalledSparePartEntity entity = new DeviceInstalledSparePartEntity();
		entity.setId(6);
		entity.setDeviceId(9);
		entity.setSparePartId(15);
		entity.setPriceNetto(new BigDecimal("49.90"));
		entity.setDate(LocalDateTime.of(2026, 12, 3, 9, 45));
		return entity;
	}

	@Test
	void mapsTheNetPriceColumnIntoMoney() {
		DeviceInstalledSparePart sparePart = mapper.toDomain(entity());

		assertThat(sparePart.getId()).isEqualTo(6);
		assertThat(sparePart.getDeviceId()).isEqualTo(DeviceId.of(9));
		assertThat(sparePart.getSparePartId()).isEqualTo(15);
		assertThat(sparePart.getPriceNet()).isEqualTo(Money.of("49.90"));
		assertThat(sparePart.getDate()).isEqualTo(LocalDateTime.of(2026, 12, 3, 9, 45));
	}

	@Test
	void roundTripKeepsEveryColumn() {
		DeviceInstalledSparePartEntity entity = entity();

		assertThat(mapper.toEntity(mapper.toDomain(entity))).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(entity);
	}

	@Test
	void missingPriceStaysMissing() {
		DeviceInstalledSparePartEntity entity = entity();
		entity.setPriceNetto(null);

		assertThat(mapper.toDomain(entity).getPriceNet()).isNull();
		assertThat(mapper.toEntity(mapper.toDomain(entity)).getPriceNetto()).isNull();
	}

	@Test
	void nullsAreMappedToNull() {
		assertThat(mapper.toDomain(null)).isNull();
		assertThat(mapper.toEntity(null)).isNull();
		assertThat(mapper.toBigDecimal(null)).isNull();
		assertThat(mapper.deviceIdToInteger(null)).isNull();
	}
}