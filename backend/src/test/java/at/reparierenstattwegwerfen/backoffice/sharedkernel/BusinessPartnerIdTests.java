package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class BusinessPartnerIdTests {

	@Test
	void acceptsPositiveValues() {
		assertThat(BusinessPartnerId.of(1).value()).isEqualTo(1);
		assertThat(BusinessPartnerId.of(42)).isEqualTo(new BusinessPartnerId(42));
	}

	@Test
	void rejectsValuesBelowOne() {
		assertThatThrownBy(() -> new BusinessPartnerId(0))
			.isInstanceOf(DomainValidationException.class)
			.hasMessageContaining("must be greater or equal than 1");
		assertThatThrownBy(() -> new BusinessPartnerId(-5)).isInstanceOf(DomainValidationException.class);
	}

	@Test
	void rejectsMissingValues() {
		assertThatThrownBy(() -> BusinessPartnerId.of(null)).isInstanceOf(NullPointerException.class);
	}

	@Test
	void convertsNullableValues() {
		assertThat(BusinessPartnerId.ofNullable(null)).isNull();
		assertThat(BusinessPartnerId.ofNullable(7)).isEqualTo(BusinessPartnerId.of(7));
		assertThat(BusinessPartnerId.valueOrNull(null)).isNull();
		assertThat(BusinessPartnerId.valueOrNull(BusinessPartnerId.of(7))).isEqualTo(7);
	}

	@Test
	void printsTheNumber() {
		assertThat(BusinessPartnerId.of(12)).hasToString("12");
	}
}