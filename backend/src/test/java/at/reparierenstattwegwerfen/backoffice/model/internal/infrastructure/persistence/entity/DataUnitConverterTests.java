package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.entity;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.DataUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DataUnitConverterTests {

	private final DataUnitConverter converter = new DataUnitConverter();

	@ParameterizedTest
	@EnumSource(DataUnit.class)
	void everyUnitSurvivesAConversionRoundTrip(DataUnit unit) {
		String column = converter.convertToDatabaseColumn(unit);

		assertThat(column).isEqualTo(unit.getSuffix());
		assertThat(converter.convertToEntityAttribute(column)).isEqualTo(unit);
	}

	@Test
	void nullStaysNullInBothDirections() {
		assertThat(converter.convertToDatabaseColumn(null)).isNull();
		assertThat(converter.convertToEntityAttribute(null)).isNull();
	}

	@Test
	void unknownSuffixIsRejected() {
		assertThatThrownBy(() -> converter.convertToEntityAttribute("PB")).isInstanceOf(IllegalArgumentException.class);
	}
}