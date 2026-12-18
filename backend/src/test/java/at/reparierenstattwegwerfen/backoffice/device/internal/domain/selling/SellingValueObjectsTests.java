package at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class SellingValueObjectsTests {

	@Test
	void noAccessoriesRecordedMeansAllUnknown() {
		SellingAccessories none = SellingAccessories.none();

		assertThat(none.getCharger()).isNull();
		assertThat(none.getChargingCable()).isNull();
		assertThat(none.getOriginalPackaging()).isNull();
	}

	@Test
	void accessoriesAreComparedByValue() {
		assertThat(new SellingAccessories(true, false, null)).isEqualTo(new SellingAccessories(true, false, null));
		assertThat(new SellingAccessories(true, false, null)).isNotEqualTo(new SellingAccessories(true, true, null));
		assertThat(SellingAccessories.none()).isEqualTo(new SellingAccessories(null, null, null));
	}

	@Test
	void noSellingDetailsMeansNoDateAndNoPrice() {
		SellingDetails none = SellingDetails.none();

		assertThat(none.getDate()).isNull();
		assertThat(none.getPrice()).isNull();
	}

	@Test
	void sellingDetailsAreComparedByValue() {
		SellingDetails details = new SellingDetails(LocalDate.of(2026, 1, 2), Money.of("10.00"));

		assertThat(details).isEqualTo(new SellingDetails(LocalDate.of(2026, 1, 2), Money.of("10.0")));
		assertThat(details).isNotEqualTo(new SellingDetails(LocalDate.of(2026, 1, 3), Money.of("10.00")));
	}
}