package at.reparierenstattwegwerfen.backoffice.device.internal.application.activity;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.Price;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class PriceTests {

	@Test
	void formatsGermanEuroWithGroupingAndTwoDecimals() {
		String formatted = new Price(1234.5).formatAsEuro();

		assertThat(formatted).startsWith("€").contains("1.234,50");
	}
}