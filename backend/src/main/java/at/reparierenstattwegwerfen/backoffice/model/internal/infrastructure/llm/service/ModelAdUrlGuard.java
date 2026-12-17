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
class ModelAdUrlGuard {

	private final List<String> allowedHosts;

	ModelAdUrlGuard(List<String> allowedHosts) {
		this.allowedHosts = List.copyOf(allowedHosts);
	}

	URI check(String url) {
		if (url == null || url.isBlank()) {
			throw new DomainValidationException("The ad URL must not be empty");
		}
		try {
			return check(new URI(url.strip()));
		} catch (URISyntaxException exception) {
			throw new DomainValidationException("The ad URL is not a valid URL");
		}
	}

	URI check(URI uri) {
		String host = uri.getHost() == null ? null : uri.getHost().toLowerCase(Locale.ROOT);
		if (host == null || !isAllowedHost(host)) {
			throw new DomainValidationException("Ads can only be loaded from " + String.join(", ", allowedHosts));
		}
		return uri;
	}

	private boolean isAllowedHost(String host) {
		return allowedHosts.stream()
			.anyMatch(allowed -> host.equals(allowed) || host.endsWith("." + allowed));
	}
}