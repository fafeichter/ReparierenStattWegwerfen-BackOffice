package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class MoneyTests {

	@Test
	void roundTripsDoubleExactly() {
		assertThat(Money.of(19.99).toDouble()).isEqualTo(19.99);
		assertThat(Money.toDouble(Money.of(0.1))).isEqualTo(0.1);
	}

	@Test
	void nullSafeConversions() {
		assertThat(Money.of((Double) null)).isNull();
		assertThat(Money.toDouble(null)).isNull();
	}

	@Test
	void equalityIsValueBased() {
		assertThat(Money.of(5.0)).isEqualTo(Money.of(5.0));
	}

	@Test
	void zeroIsNeutralForAddAndSubtract() {
		assertThat(Money.ZERO.add(Money.of(2.5))).isEqualTo(Money.of(2.5));
		assertThat(Money.ZERO.subtract(Money.of(2.5))).isEqualTo(Money.of(-2.5));
		assertThat(Money.ZERO.isNegative()).isFalse();
	}

	@Test
	void toBigDecimalIsNullSafeAndKeepsScaleTwo() {
		assertThat(Money.toBigDecimal(null)).isNull();
		assertThat(Money.toBigDecimal(Money.of(5.0)).toPlainString()).isEqualTo("5.00");
	}

	@Test
	void roundsHalfUpToCents() {
		assertThat(Money.of(new BigDecimal("0.005"))).isEqualTo(Money.of(0.01));
	}
}