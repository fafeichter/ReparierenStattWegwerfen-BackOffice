package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class AdUrlTests {

	@Test
	void stripsWhitespaceAndKeepsTheUrl() {
		AdUrl url = AdUrl.of("  https://www.willhaben.at/iad/macbook-1  ");

		assertThat(url.value()).isEqualTo("https://www.willhaben.at/iad/macbook-1");
		assertThat(url).hasToString("https://www.willhaben.at/iad/macbook-1");
		assertThat(url.host()).isEqualTo("www.willhaben.at");
	}

	@ParameterizedTest
	@ValueSource(strings = {"", "   ", "ftp://www.willhaben.at/ad", "https:///no-host", "/relative/path", "not a url"})
	void rejectsUrlsThatAreNotAbsoluteHttpUrls(String value) {
		assertThatThrownBy(() -> AdUrl.of(value)).isInstanceOf(DomainValidationException.class);
	}

	@Test
	void rejectsTooLongUrls() {
		String tooLong = "https://www.willhaben.at/" + "a".repeat(AdUrl.MAX_LENGTH);

		assertThatThrownBy(() -> AdUrl.of(tooLong)).isInstanceOf(DomainValidationException.class);
	}

	@Test
	void convertsNullableValues() {
		assertThat(AdUrl.ofNullable(null)).isNull();
		assertThat(AdUrl.valueOrNull(null)).isNull();
		assertThat(AdUrl.valueOrNull(AdUrl.of("https://www.willhaben.at/ad"))).isEqualTo("https://www.willhaben.at/ad");
	}
}