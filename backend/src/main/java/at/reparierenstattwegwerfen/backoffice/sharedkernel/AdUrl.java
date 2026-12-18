package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import org.jspecify.annotations.NonNull;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.Objects;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
public record AdUrl(String value) {

	public static final int MAX_LENGTH = 512;

	public AdUrl {
		Objects.requireNonNull(value, "ad URL must not be null");
		value = value.strip();

		if (value.isEmpty() || value.length() > MAX_LENGTH) {
			throw new DomainValidationException("Ad URL must be between 1 and " + MAX_LENGTH + " characters long");
		}

        URI uri;
		try {
			uri = new URI(value);
		} catch (URISyntaxException exception) {
			throw new DomainValidationException("Ad URL is not a valid URL: " + value);
		}

        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
		if (!scheme.equals("http") && !scheme.equals("https") || uri.getHost() == null) {
			throw new DomainValidationException("Ad URL must be an absolute http(s) URL: " + value);
		}
	}

	public static AdUrl of(String value) {
		return new AdUrl(value);
	}

	public static AdUrl ofNullable(String value) {
		return value == null ? null : new AdUrl(value);
	}

	public static String valueOrNull(AdUrl url) {
		return url == null ? null : url.value();
	}

	public String host() {
		return URI.create(value).getHost();
	}

	@Override
    public @NonNull String toString() {
		return value;
	}
}