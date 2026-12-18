package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainValidationException;
import org.jspecify.annotations.NonNull;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
public record EmailAddress(String value) {

	public static final int MAX_LENGTH = 256;

	private static final Pattern FORMAT = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s.]+");

	public EmailAddress {
		Objects.requireNonNull(value, "e-mail address must not be null");
		value = value.strip();

		if (value.length() > MAX_LENGTH || !FORMAT.matcher(value).matches()) {
			throw new DomainValidationException("Invalid e-mail address: '" + value + "'");
		}
	}

	public static EmailAddress of(String value) {
		return new EmailAddress(value);
	}

	public static EmailAddress ofNullable(String value) {
		return value == null || value.isBlank() ? null : new EmailAddress(value);
	}

	public static String valueOrNull(EmailAddress email) {
		return email == null ? null : email.value();
	}

	@Override
	public @NonNull String toString() {
		return value;
	}
}