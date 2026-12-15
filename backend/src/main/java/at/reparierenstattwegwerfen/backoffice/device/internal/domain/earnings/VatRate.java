package at.reparierenstattwegwerfen.backoffice.device.internal.domain.earnings;

import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
public class VatRate {

	public static final VatRate AUSTRIA = new VatRate(20);

	double percent;

	public double vatPortionOfGross(double gross) {
		return gross * percent / (100 + percent);
	}
}