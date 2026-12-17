package at.reparierenstattwegwerfen.backoffice.device.internal.domain.earnings;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import lombok.Value;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
public class VatRate {

	public static final VatRate AUSTRIA = new VatRate(BigDecimal.valueOf(20));

	private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
	private static final int INTERMEDIATE_SCALE = 10;
	BigDecimal percent;

	public Money vatPortionOfGross(Money gross) {
		BigDecimal portion = gross.getAmount()
			.multiply(percent)
			.divide(percent.add(HUNDRED), INTERMEDIATE_SCALE, RoundingMode.HALF_UP);
		return Money.of(portion);
	}

	public Money vatPortionOfMargin(Money grossMargin) {
		return vatPortionOfGross(grossMargin).max(Money.ZERO);
	}
}
