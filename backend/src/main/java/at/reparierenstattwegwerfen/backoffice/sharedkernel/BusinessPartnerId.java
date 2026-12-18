package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import org.jspecify.annotations.NonNull;

import java.util.Objects;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
public record BusinessPartnerId(int value) {

	public BusinessPartnerId {
		if (value < 1) {
			throw new DomainValidationException("BusinessPartnerId must be greater or equal than 1 but was " + value);
		}
	}

	public static BusinessPartnerId of(Integer value) {
		return new BusinessPartnerId(Objects.requireNonNull(value, "BusinessPartnerId must not be null"));
	}

	public static BusinessPartnerId ofNullable(Integer value) {
		return value == null ? null : new BusinessPartnerId(value);
	}

	public static Integer valueOrNull(BusinessPartnerId id) {
		return id == null ? null : id.value();
	}

	@Override
	public @NonNull String toString() {
		return String.valueOf(value);
	}
}