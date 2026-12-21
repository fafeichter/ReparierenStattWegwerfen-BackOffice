package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainValidationException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Locale;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
final class ModelAdUrlGuard {

	private static final List<String> ALLOWED_HOSTS = List.of("willhaben.at", "kleinanzeigen.de");

	private ModelAdUrlGuard() {
	}

	static URI check(String url) {
		URI uri = toAdUri(url);
		String host = uri.getHost() == null ? null : uri.getHost().toLowerCase(Locale.ROOT);

		if (host == null || !isAllowedHost(host)) {
			throw new DomainValidationException("Ads can only be loaded from " + String.join(", ", ALLOWED_HOSTS));
		}

		return uri;
	}

	private static URI toAdUri(String url) {
		if (url == null || url.isBlank()) {
			throw new DomainValidationException("The ad URL must not be empty");
		}

		try {
			return new URI(url.strip());
		} catch (URISyntaxException exception) {
			throw new DomainValidationException("The ad URL is not a valid URL");
		}
	}

	private static boolean isAllowedHost(String host) {
		return ALLOWED_HOSTS.stream()
			.anyMatch(allowed -> host.equals(allowed) || host.endsWith("." + allowed));
	}
}