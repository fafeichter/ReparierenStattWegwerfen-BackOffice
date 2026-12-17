package at.reparierenstattwegwerfen.backoffice.model.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class ModelAdUrlGuardTests {

	private final ModelAdUrlGuard guard = new ModelAdUrlGuard(List.of("willhaben.at", "kleinanzeigen.de"));

	@Test
	void acceptsAllowedHostsAndTheirSubdomains() {
		assertThat(guard.check("https://www.willhaben.at/iad/kaufen-und-verkaufen/d/macbook-123")).isNotNull();
		assertThat(guard.check("https://kleinanzeigen.de/s-anzeige/ipad/1")).isNotNull();
		assertThat(guard.check("https://WWW.Kleinanzeigen.de/s-anzeige/ipad/1")).isNotNull();
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"http://localhost:8080/actuator/env",
		"http://169.254.169.254/latest/meta-data/",
		"https://evil.example/willhaben.at",
		"https://willhaben.at.evil.example/",
		"https://notwillhaben.at/",
		"file:///etc/passwd",
		"not a url",
		""
	})
	void rejectsOtherHosts(String url) {
		assertThatThrownBy(() -> guard.check(url)).isInstanceOf(DomainValidationException.class);
	}
}