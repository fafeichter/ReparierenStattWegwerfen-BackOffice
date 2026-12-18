package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.persistence.entity;

import at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware.DataUnit;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * @author Fabian Feichter
 * @since 09.06.2026
 */
@Converter
public class DataUnitConverter implements AttributeConverter<DataUnit, String> {

	@Override
	public String convertToDatabaseColumn(DataUnit unit) {
		return unit == null ? null : unit.getSuffix();
	}

	@Override
	public DataUnit convertToEntityAttribute(String suffix) {
		return suffix == null ? null : DataUnit.fromSuffix(suffix);
	}
}