package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import org.jspecify.annotations.NonNull;

import java.util.Objects;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
public record DeviceId(int value) {

	public DeviceId {
		if (value < 1) {
			throw new DomainValidationException("DeviceId must be greater or equal than 1 but was " + value);
		}
	}

	public static DeviceId of(Integer value) {
		return new DeviceId(Objects.requireNonNull(value, "DeviceId must not be null"));
	}

	public static DeviceId ofNullable(Integer value) {
		return value == null ? null : new DeviceId(value);
	}

	public static Integer valueOrNull(DeviceId id) {
		return id == null ? null : id.value();
	}

	@Override
	public @NonNull String toString() {
		return String.valueOf(value);
	}
}