package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class IdentifierAndAdUrlTests {

	@Test
	void idsAreValueObjects() {
		assertThat(DeviceId.of(5)).isEqualTo(new DeviceId(5));
		assertThat(ModelId.ofNullable(null)).isNull();
		assertThat(BusinessPartnerId.valueOrNull(new BusinessPartnerId(3))).isEqualTo(3);
		assertThat(BusinessPartnerId.valueOrNull(null)).isNull();
	}

	@Test
	void idsMustBePositive() {
		assertThatThrownBy(() -> new DeviceId(0)).isInstanceOf(DomainValidationException.class);
		assertThatThrownBy(() -> DeviceId.of(null)).isInstanceOf(NullPointerException.class);
	}

	@Test
	void adUrlKeepsAbsoluteHttpUrls() {
		AdUrl url = AdUrl.of(" https://www.willhaben.at/iad/kaufen-und-verkaufen/d/macbook-123 ");

		assertThat(url.value()).isEqualTo("https://www.willhaben.at/iad/kaufen-und-verkaufen/d/macbook-123");
		assertThat(url.host()).isEqualTo("www.willhaben.at");
	}

	@ParameterizedTest
	@ValueSource(strings = {"", "willhaben.at/ad", "ftp://www.willhaben.at/ad", "https:///ad", "not a url"})
	void adUrlRejectsInvalidUrls(String value) {
		assertThatThrownBy(() -> AdUrl.of(value)).isInstanceOf(DomainValidationException.class);
	}
}
