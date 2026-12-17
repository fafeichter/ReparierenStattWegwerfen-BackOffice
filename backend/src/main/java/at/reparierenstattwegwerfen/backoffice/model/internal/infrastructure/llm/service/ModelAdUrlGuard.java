package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainValidationException;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class ModelAdUrlGuard {

	private static final Set<String> ALLOWED_SCHEMES = Set.of("http", "https");

	private final List<String> allowedHosts;
	private final HostResolver resolver;

	ModelAdUrlGuard(List<String> allowedHosts) {
		this(allowedHosts, InetAddress::getAllByName);
	}

	ModelAdUrlGuard(List<String> allowedHosts, HostResolver resolver) {
		this.allowedHosts = List.copyOf(allowedHosts);
		this.resolver = resolver;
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
		String scheme = uri.getScheme() == null ? null : uri.getScheme().toLowerCase(Locale.ROOT);
		if (scheme == null || !ALLOWED_SCHEMES.contains(scheme)) {
			throw new DomainValidationException("Only http and https ad URLs are supported");
		}
		if (uri.getRawUserInfo() != null) {
			throw new DomainValidationException("Ad URLs must not contain credentials");
		}
		if (uri.getPort() != -1 && uri.getPort() != 80 && uri.getPort() != 443) {
			throw new DomainValidationException("Ad URLs must use the default port");
		}
		String host = uri.getHost() == null ? null : uri.getHost().toLowerCase(Locale.ROOT);
		if (host == null || !isAllowedHost(host)) {
			throw new DomainValidationException("Ads can only be loaded from " + String.join(", ", allowedHosts));
		}
		requirePublicAddresses(host);

		return uri;
	}

	private boolean isAllowedHost(String host) {
		String normalized = host.endsWith(".") ? host.substring(0, host.length() - 1) : host;
		return allowedHosts.stream()
			.anyMatch(allowed -> normalized.equals(allowed) || normalized.endsWith("." + allowed));
	}

	private void requirePublicAddresses(String host) {
		InetAddress[] addresses;
		try {
			addresses = resolver.resolve(host);
		} catch (UnknownHostException exception) {
			throw new DomainValidationException("The ad host " + host + " could not be resolved");
		}
		for (InetAddress address : addresses) {
			if (!isPublic(address)) {
				throw new DomainValidationException("The ad host " + host + " resolves to a non-public address");
			}
		}
	}

	static boolean isPublic(InetAddress address) {
		if (address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isLinkLocalAddress()
			|| address.isSiteLocalAddress() || address.isMulticastAddress()) {
			return false;
		}
		byte[] bytes = address.getAddress();
		if (address instanceof Inet4Address) {
			int first = bytes[0] & 0xFF;
			int second = bytes[1] & 0xFF;
			return first != 0                                        // 0.0.0.0/8 "this network"
				&& !(first == 100 && second >= 64 && second <= 127) // 100.64.0.0/10 carrier-grade NAT
				&& !(first == 192 && second == 0 && (bytes[2] & 0xFF) == 0) // 192.0.0.0/24 IETF protocol
				&& !(first == 198 && (second == 18 || second == 19)) // 198.18.0.0/15 benchmarking
				&& first < 240;                                     // 240.0.0.0/4 reserved + broadcast
		}
		if (address instanceof Inet6Address) {
			int first = bytes[0] & 0xFF;
			if ((first & 0xFE) == 0xFC) {                           // fc00::/7 unique local
				return false;
			}
			if (isIpv4Mapped(bytes)) {
				byte[] v4 = {bytes[12], bytes[13], bytes[14], bytes[15]};
				try {
					return isPublic(InetAddress.getByAddress(v4));
				} catch (UnknownHostException exception) {
					return false;
				}
			}
		}
		return true;
	}

	private static boolean isIpv4Mapped(byte[] bytes) {
		for (int i = 0; i < 10; i++) {
			if (bytes[i] != 0) {
				return false;
			}
		}
		return (bytes[10] & 0xFF) == 0xFF && (bytes[11] & 0xFF) == 0xFF;
	}

	@FunctionalInterface
	interface HostResolver {
		InetAddress[] resolve(String host) throws UnknownHostException;
	}
}
