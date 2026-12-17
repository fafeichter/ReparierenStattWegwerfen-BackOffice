package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class ModelAdUrlGuardTests {

	private static final List<String> ALLOWED = List.of("willhaben.at", "kleinanzeigen.de");

	private static ModelAdUrlGuard resolvingTo(String ip) {
		return new ModelAdUrlGuard(ALLOWED, _ -> new InetAddress[]{InetAddress.getByName(ip)});
	}

	@Test
	void acceptsAllowedHostsAndSubdomainsWithPublicAddresses() {
		ModelAdUrlGuard guard = resolvingTo("93.184.216.34");

		assertThat(guard.check("https://www.willhaben.at/iad/kaufen-und-verkaufen/d/macbook-123")).isNotNull();
		assertThat(guard.check("https://kleinanzeigen.de/s-anzeige/ipad/1")).isNotNull();
		assertThat(guard.check("http://www.kleinanzeigen.de:443/s-anzeige/ipad/1")).isNotNull();
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"http://localhost:8080/actuator/env",
		"http://169.254.169.254/latest/meta-data/",
		"https://evil.example/willhaben.at",
		"https://willhaben.at.evil.example/",
		"https://notwillhaben.at/",
		"file:///etc/passwd",
		"ftp://www.willhaben.at/",
		"https://user:pass@www.willhaben.at/",
		"https://www.willhaben.at:8443/",
		"not a url",
		""
	})
	void rejectsUrlsOutsideTheAllowlist(String url) {
		assertThatThrownBy(() -> resolvingTo("93.184.216.34").check(url))
			.isInstanceOf(DomainValidationException.class);
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"127.0.0.1", "10.0.0.1", "172.16.5.4", "192.168.1.1", "169.254.169.254", "0.0.0.0", "100.64.0.1",
		"::1", "fd00::1", "fe80::1", "::ffff:127.0.0.1"
	})
	void rejectsAllowedHostsThatResolveToInternalAddresses(String ip) {
		assertThatThrownBy(() -> resolvingTo(ip).check("https://www.willhaben.at/ad"))
			.isInstanceOf(DomainValidationException.class)
			.hasMessageContaining("non-public");
	}

	@Test
	void rejectsUnresolvableHosts() {
		ModelAdUrlGuard guard = new ModelAdUrlGuard(ALLOWED, host -> {
			throw new UnknownHostException(host);
		});

		assertThatThrownBy(() -> guard.check("https://www.willhaben.at/ad"))
			.isInstanceOf(DomainValidationException.class);
	}
}
