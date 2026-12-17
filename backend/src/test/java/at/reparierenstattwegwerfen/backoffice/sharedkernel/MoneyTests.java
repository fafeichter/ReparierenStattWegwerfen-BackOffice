package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class MoneyTests {

	@Test
	void keepsDecimalAmountsExactly() {
		assertThat(Money.of("19.99").getAmount()).isEqualTo(new BigDecimal("19.99"));
		assertThat(Money.of("0.1")).isEqualTo(Money.of(new BigDecimal("0.10")));
		assertThat(Money.of("0.10").add(Money.of("0.20"))).isEqualTo(Money.of("0.30"));
	}

	@Test
	void factoriesRejectNull() {
		assertThatThrownBy(() -> Money.of((String) null)).isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> Money.of((BigDecimal) null)).isInstanceOf(NullPointerException.class);
	}

	@Test
	void ofNullableMakesAbsenceExplicit() {
		assertThat(Money.ofNullable(null)).isEmpty();
		assertThat(Money.ofNullable(new BigDecimal("2.5"))).contains(Money.of("2.50"));
	}

	@Test
	void equalityIsValueBased() {
		assertThat(Money.of("5.0")).isEqualTo(Money.of("5.0"));
	}

	@Test
	void zeroIsNeutralForAddAndSubtract() {
		assertThat(Money.ZERO.add(Money.of("2.5"))).isEqualTo(Money.of("2.5"));
		assertThat(Money.ZERO.subtract(Money.of("2.5"))).isEqualTo(Money.of("-2.5"));
		assertThat(Money.ZERO.isNegative()).isFalse();
		assertThat(Money.ZERO.isZero()).isTrue();
	}

	@Test
	void comparesByAmount() {
		assertThat(Money.of("1.00")).isLessThan(Money.of("1.01"));
		assertThat(Money.of("2.00")).isEqualByComparingTo(Money.of("2"));
		assertThat(Money.of("-3.00").max(Money.ZERO)).isEqualTo(Money.ZERO);
		assertThat(Money.of("3.00").max(Money.ZERO)).isEqualTo(Money.of("3.00"));
	}

	@Test
	void signHelpers() {
		assertThat(Money.of("0.01").isPositive()).isTrue();
		assertThat(Money.of("-0.01").isNegative()).isTrue();
		assertThat(Money.of("4.20").negate()).isEqualTo(Money.of("-4.20"));
	}

	@Test
	void amountOrNullIsNullSafeAndKeepsScaleTwo() {
		assertThat(Money.amountOrNull(null)).isNull();
		assertThat(Money.amountOrNull(Money.of("5.0")).toPlainString()).isEqualTo("5.00");
	}

	@Test
	void roundsHalfUpToCents() {
		assertThat(Money.of(new BigDecimal("0.005"))).isEqualTo(Money.of("0.01"));
	}
}
