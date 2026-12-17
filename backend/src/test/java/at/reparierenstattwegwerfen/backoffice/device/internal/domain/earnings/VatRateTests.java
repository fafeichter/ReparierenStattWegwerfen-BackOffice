package at.reparierenstattwegwerfen.backoffice.device.internal.domain.earnings;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class VatRateTests {

	@Test
	void austrianRateIsTwentyPercent() {
		assertThat(VatRate.AUSTRIA.getPercent()).isEqualByComparingTo("20");
	}

	@Test
	void vatPortionOfGrossIsExtractedFromTheGrossAmount() {
		assertThat(VatRate.AUSTRIA.vatPortionOfGross(Money.of("120.00"))).isEqualTo(Money.of("20.00"));
	}

	@Test
	void vatPortionIsRoundedHalfUpToCents() {
		assertThat(VatRate.AUSTRIA.vatPortionOfGross(Money.of("100.00"))).isEqualTo(Money.of("16.67"));
	}

	@Test
	void vatPortionOfZeroIsZero() {
		assertThat(VatRate.AUSTRIA.vatPortionOfGross(Money.ZERO)).isEqualTo(Money.ZERO);
	}

	@Test
	void customRateIsApplied() {
		VatRate tenPercent = new VatRate(BigDecimal.TEN);

		assertThat(tenPercent.vatPortionOfGross(Money.of("110.00"))).isEqualTo(Money.of("10.00"));
	}

	@Test
	void marginVatEqualsGrossVatForAPositiveMargin() {
		assertThat(VatRate.AUSTRIA.vatPortionOfMargin(Money.of("120.00"))).isEqualTo(Money.of("20.00"));
	}

	@Test
	void negativeMarginCarriesNoVatCredit() {
		assertThat(VatRate.AUSTRIA.vatPortionOfMargin(Money.of("-120.00"))).isEqualTo(Money.ZERO);
	}
}
