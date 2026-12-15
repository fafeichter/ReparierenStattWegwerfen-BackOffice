package at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import lombok.Value;

import java.time.LocalDate;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
public class SellingDetails {
	LocalDate date;
	Money price;

	public static SellingDetails none() {
		return new SellingDetails(null, null);
	}
}