package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class EmailAddressTests {

	@Test
	void stripsWhitespaceAndKeepsTheAddress() {
		EmailAddress email = EmailAddress.of("  max@example.com ");

		assertThat(email.value()).isEqualTo("max@example.com");
		assertThat(email).hasToString("max@example.com");
	}

	@ParameterizedTest
	@ValueSource(strings = {"", "max", "max@", "@example.com", "max@example", "max@@example.com", "ma x@example.com"})
	void rejectsInvalidAddresses(String value) {
		assertThatThrownBy(() -> EmailAddress.of(value)).isInstanceOf(DomainValidationException.class);
	}

	@Test
	void rejectsTooLongAddresses() {
		String tooLong = "a".repeat(EmailAddress.MAX_LENGTH) + "@example.com";

		assertThatThrownBy(() -> EmailAddress.of(tooLong)).isInstanceOf(DomainValidationException.class);
	}

	@Test
	void convertsNullableValues() {
		assertThat(EmailAddress.ofNullable(null)).isNull();
		assertThat(EmailAddress.ofNullable("   ")).isNull();
		assertThat(EmailAddress.ofNullable("max@example.com")).isEqualTo(EmailAddress.of("max@example.com"));
		assertThat(EmailAddress.valueOrNull(null)).isNull();
		assertThat(EmailAddress.valueOrNull(EmailAddress.of("max@example.com"))).isEqualTo("max@example.com");
	}
}