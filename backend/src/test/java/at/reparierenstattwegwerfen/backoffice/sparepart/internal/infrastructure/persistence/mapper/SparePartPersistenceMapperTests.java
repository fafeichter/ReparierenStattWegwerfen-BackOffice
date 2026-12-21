package at.reparierenstattwegwerfen.backoffice.sparepart.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.sparepart.internal.domain.SparePart;
import at.reparierenstattwegwerfen.backoffice.sparepart.internal.domain.SparePartAvailableModelSeries;
import at.reparierenstattwegwerfen.backoffice.sparepart.internal.infrastructure.persistence.entity.SparePartAvailableModelSeriesEntity;
import at.reparierenstattwegwerfen.backoffice.sparepart.internal.infrastructure.persistence.entity.SparePartEntity;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class SparePartPersistenceMapperTests {

	private final SparePartPersistenceMapper mapper = new SparePartPersistenceMapperImpl();

	private static SparePartEntity sparePartEntity() {
		SparePartEntity entity = new SparePartEntity();
		entity.setId(3);
		entity.setName("Battery");
		entity.setSortOrder(30);
		return entity;
	}

	@Test
	void sparePartRoundTripKeepsEveryColumn() {
		SparePartEntity entity = sparePartEntity();

		SparePart sparePart = mapper.toDomain(entity);

		assertThat(sparePart.getName()).isEqualTo("Battery");
		assertThat(sparePart.getSortOrder()).isEqualTo(30);
		assertThat(mapper.toEntity(sparePart)).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(entity);
	}

	@Test
	void availableModelSeriesRoundTripKeepsTheSparePart() {
		SparePartAvailableModelSeriesEntity entity = new SparePartAvailableModelSeriesEntity();
		entity.setId(9);
		entity.setSparePart(sparePartEntity());
		entity.setModelSeriesId(2);

		SparePartAvailableModelSeries available = mapper.toDomain(entity);

		assertThat(available.getModelSeriesId()).isEqualTo(2);
		assertThat(available.getSparePart().getName()).isEqualTo("Battery");
		assertThat(mapper.toEntity(available)).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(entity);
	}

	@Test
	void nullsAreMappedToNull() {
		assertThat(mapper.toDomain((SparePartEntity) null)).isNull();
		assertThat(mapper.toEntity((SparePart) null)).isNull();
		assertThat(mapper.toDomain((SparePartAvailableModelSeriesEntity) null)).isNull();
		assertThat(mapper.toEntity((SparePartAvailableModelSeries) null)).isNull();
	}
}