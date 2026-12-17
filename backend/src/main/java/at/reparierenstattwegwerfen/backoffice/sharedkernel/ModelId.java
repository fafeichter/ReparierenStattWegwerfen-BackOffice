package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import java.util.Objects;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
public record ModelId(int value) {

	public ModelId {
		if (value <= 0) {
			throw new DomainValidationException("ModelId must be positive but was " + value);
		}
	}

	public static ModelId of(Integer value) {
		return new ModelId(Objects.requireNonNull(value, "ModelId must not be null"));
	}

	public static ModelId ofNullable(Integer value) {
		return value == null ? null : new ModelId(value);
	}

	public static Integer valueOrNull(ModelId id) {
		return id == null ? null : id.value();
	}

	@Override
	public String toString() {
		return String.valueOf(value);
	}
}
