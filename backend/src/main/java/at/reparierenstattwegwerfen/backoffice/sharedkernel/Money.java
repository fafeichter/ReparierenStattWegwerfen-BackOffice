package at.reparierenstattwegwerfen.backoffice.sharedkernel;

import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.Optional;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
@EqualsAndHashCode
public final class Money implements Comparable<Money> {

	public static final Money ZERO = new Money(BigDecimal.ZERO);
	private static final int SCALE = 2;
	private final BigDecimal amount;

	private Money(BigDecimal amount) {
		this.amount = Objects.requireNonNull(amount, "amount must not be null").setScale(SCALE, RoundingMode.HALF_UP);
	}

	public static Money of(String amount) {
		return new Money(new BigDecimal(Objects.requireNonNull(amount, "amount must not be null")));
	}

	public static Money of(BigDecimal amount) {
		return new Money(amount);
	}

	public static Optional<Money> ofNullable(BigDecimal amount) {
		return Optional.ofNullable(amount).map(Money::new);
	}

	public static BigDecimal amountOrNull(Money money) {
		return money == null ? null : money.amount;
	}

	public Money add(Money other) {
		return new Money(amount.add(other.amount));
	}

	public Money subtract(Money other) {
		return new Money(amount.subtract(other.amount));
	}

	public Money negate() {
		return new Money(amount.negate());
	}

	public Money max(Money other) {
		return compareTo(other) >= 0 ? this : other;
	}

	public boolean isZero() {
		return amount.signum() == 0;
	}

	public boolean isNegative() {
		return amount.signum() < 0;
	}

	public boolean isPositive() {
		return amount.signum() > 0;
	}

	@Override
	public int compareTo(Money other) {
		return amount.compareTo(other.amount);
	}
}
