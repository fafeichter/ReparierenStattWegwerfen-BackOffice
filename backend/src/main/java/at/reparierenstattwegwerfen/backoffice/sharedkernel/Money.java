package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
@EqualsAndHashCode
public final class Money {

	private static final int SCALE = 2;

	public static final Money ZERO = new Money(BigDecimal.ZERO);

	private final BigDecimal amount;

	private Money(BigDecimal amount) {
		this.amount = amount.setScale(SCALE, RoundingMode.HALF_UP);
	}

	public static Money of(Double amount) {
		return amount == null ? null : new Money(BigDecimal.valueOf(amount));
	}

	public static Money of(BigDecimal amount) {
		return amount == null ? null : new Money(amount);
	}

	public static BigDecimal toBigDecimal(Money money) {
		return money == null ? null : money.amount;
	}

	public static Double toDouble(Money money) {
		return money == null ? null : money.toDouble();
	}

	public Double toDouble() {
		return amount.doubleValue();
	}

	public Money add(Money other) {
		return new Money(amount.add(other.amount));
	}

	public Money subtract(Money other) {
		return new Money(amount.subtract(other.amount));
	}

	public boolean isNegative() {
		return amount.signum() < 0;
	}
}