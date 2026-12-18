package at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity;

import lombok.Value;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * @author Fabian Feichter
 * @since 25.09.2026
 */
@Value
public class Price {

	BigDecimal amount;

	public String formatAsEuro() {
		DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.GERMAN);
		symbols.setCurrencySymbol("€");
		return new DecimalFormat("¤ #,##0.00", symbols)
			.format(amount);
	}
}