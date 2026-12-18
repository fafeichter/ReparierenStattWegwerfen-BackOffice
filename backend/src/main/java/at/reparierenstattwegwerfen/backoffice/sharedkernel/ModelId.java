package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import org.jspecify.annotations.NonNull;

import java.util.Objects;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
public record ModelId(int value) {

	public ModelId {
		if (value < 1) {
			throw new DomainValidationException("ModelId must be greater or equal than 1 but was " + value);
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
	public @NonNull String toString() {
		return String.valueOf(value);
	}
}