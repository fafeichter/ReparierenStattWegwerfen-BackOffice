package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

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
class ContactValueObjectsTests {

	@Test
	void emailAddressIsTrimmed() {
		assertThat(EmailAddress.of("  max@example.at ").value()).isEqualTo("max@example.at");
	}

	@ParameterizedTest
	@ValueSource(strings = {"max", "max@", "@example.at", "max@example", "max @example.at", "a@b@c.at"})
	void invalidEmailAddressesAreRejected(String email) {
		assertThatThrownBy(() -> EmailAddress.of(email)).isInstanceOf(DomainValidationException.class);
	}

	@Test
	void blankEmailMeansNone() {
		assertThat(EmailAddress.ofNullable(" ")).isNull();
		assertThat(EmailAddress.ofNullable(null)).isNull();
		assertThat(EmailAddress.valueOrNull(null)).isNull();
	}

	@ParameterizedTest
	@ValueSource(strings = {"+43 664 1234567", "0664/1234567", "(01) 234-5678"})
	void commonPhoneFormatsAreAccepted(String phone) {
		assertThat(PhoneNumber.of(phone).value()).isEqualTo(phone);
	}

	@ParameterizedTest
	@ValueSource(strings = {"1234", "+43 abc 123456", "call me", "++43 664 1234567"})
	void invalidPhoneNumbersAreRejected(String phone) {
		assertThatThrownBy(() -> PhoneNumber.of(phone)).isInstanceOf(DomainValidationException.class);
	}

	@Test
	void blankPhoneMeansNone() {
		assertThat(PhoneNumber.ofNullable("")).isNull();
	}

	@Test
	void phoneNumberIsTrimmedAndPrintedAsItsValue() {
		PhoneNumber phoneNumber = PhoneNumber.of("  +43 664 1234567 ");

		assertThat(phoneNumber.value()).isEqualTo("+43 664 1234567");
		assertThat(phoneNumber).hasToString("+43 664 1234567");
		assertThat(PhoneNumber.valueOrNull(phoneNumber)).isEqualTo("+43 664 1234567");
		assertThat(PhoneNumber.valueOrNull(null)).isNull();
	}

	@Test
	void tooLongPhoneNumberIsRejected() {
		String tooLong = "1".repeat(PhoneNumber.MAX_LENGTH + 1);

		assertThatThrownBy(() -> PhoneNumber.of(tooLong)).isInstanceOf(DomainValidationException.class);
	}

	@Test
	void missingPhoneNumberIsRejected() {
		assertThatThrownBy(() -> PhoneNumber.of(null)).isInstanceOf(NullPointerException.class);
	}
}