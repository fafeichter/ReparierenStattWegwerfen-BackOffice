package at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainValidationException;
import org.jspecify.annotations.NonNull;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
public record SerialNumber(String value) {

	private static final Pattern FORMAT = Pattern.compile("[A-Z0-9]{8,12}");

	public SerialNumber {
		Objects.requireNonNull(value, "serial number must not be null");
		value = value.strip().toUpperCase(Locale.ROOT);

		if (!FORMAT.matcher(value).matches()) {
			throw new DomainValidationException(
				"Serial number must consist of 8 to 12 letters and digits but was '" + value + "'");
		}
	}

	public static SerialNumber of(String value) {
		return new SerialNumber(value);
	}

	public static SerialNumber ofNullable(String value) {
		return value == null || value.isBlank() ? null : new SerialNumber(value);
	}

	public static String valueOrNull(SerialNumber serialNumber) {
		return serialNumber == null ? null : serialNumber.value();
	}

	@Override
    public @NonNull String toString() {
		return value;
	}
}