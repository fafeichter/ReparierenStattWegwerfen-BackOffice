package at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class SerialNumberTests {

	@Test
	void isNormalizedToUppercaseWithoutSurroundingWhitespace() {
		assertThat(SerialNumber.of(" c02xk1jhjg5j ").value()).isEqualTo("C02XK1JHJG5J");
		assertThat(SerialNumber.of("c02xk1jhjg5j")).isEqualTo(SerialNumber.of("C02XK1JHJG5J"));
	}

	@ParameterizedTest
	@ValueSource(strings = {"ABC", "C02XK1JHJG5J9", "C02-XK1JHJG5", "C02 XK1JHJG5", ""})
	void rejectsInvalidSerialNumbers(String value) {
		assertThatThrownBy(() -> SerialNumber.of(value)).isInstanceOf(DomainValidationException.class);
	}

	@Test
	void blankMeansNoSerialNumber() {
		assertThat(SerialNumber.ofNullable("  ")).isNull();
		assertThat(SerialNumber.ofNullable(null)).isNull();
		assertThat(SerialNumber.valueOrNull(null)).isNull();
	}

	@Test
	void printsTheValue() {
		assertThat(SerialNumber.of("C02ABCDE1234")).hasToString("C02ABCDE1234");
	}
}