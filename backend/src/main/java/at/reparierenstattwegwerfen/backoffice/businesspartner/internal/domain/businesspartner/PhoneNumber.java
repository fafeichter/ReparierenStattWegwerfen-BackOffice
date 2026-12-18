package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainValidationException;
import org.jspecify.annotations.NonNull;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
public record PhoneNumber(String value) {

	public static final int MAX_LENGTH = 64;

	private static final Pattern FORMAT = Pattern.compile("\\+?[0-9 ()/-]+");
	private static final int MIN_DIGITS = 5;

	public PhoneNumber {
		Objects.requireNonNull(value, "phone number must not be null");
		value = value.strip();
		long digits = value.chars().filter(Character::isDigit).count();

		if (value.length() > MAX_LENGTH || digits < MIN_DIGITS || !FORMAT.matcher(value).matches()) {
			throw new DomainValidationException("Invalid phone number: '" + value + "'");
		}
	}

	public static PhoneNumber of(String value) {
		return new PhoneNumber(value);
	}

	public static PhoneNumber ofNullable(String value) {
		return value == null || value.isBlank() ? null : new PhoneNumber(value);
	}

	public static String valueOrNull(PhoneNumber phoneNumber) {
		return phoneNumber == null ? null : phoneNumber.value();
	}

	@Override
	public @NonNull String toString() {
		return value;
	}
}