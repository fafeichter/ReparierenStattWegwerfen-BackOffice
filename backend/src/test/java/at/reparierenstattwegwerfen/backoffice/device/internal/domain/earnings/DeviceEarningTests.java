package at.reparierenstattwegwerfen.backoffice.device.internal.domain.earnings;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.SellingDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePart;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class DeviceEarningTests {

	private static DeviceInstalledSparePart sparePart(String price) {
		return DeviceInstalledSparePart.reconstitute().priceNet(Money.of(price)).build();
	}

	@Test
	void unsoldDeviceEarningIsNegativePurchasePriceMinusSpareParts() {
		Device device = Device.reconstitute().purchasePrice(Money.of("100.0")).build();

		Money earning = new DeviceEarning(device, List.of(sparePart("10.5"), sparePart("4.25"))).getEarning();

		assertThat(earning).isEqualTo(Money.of("-114.75"));
	}

	@Test
	void soldDeviceEarningDeductsVatAndSpareParts() {
		Device device = Device.reconstitute()
			.purchasePrice(Money.of("100.0"))
			.sellingDetails(new SellingDetails(LocalDate.of(2026, 1, 1), Money.of("250.0")))
			.build();

		Money earning = new DeviceEarning(device, List.of(sparePart("20.0"))).getEarning();

		assertThat(earning).isEqualTo(Money.of("105.0"));
	}

	@Test
	void vatIsRoundedToCentsAndEarningStaysExact() {
		Device device = Device.reconstitute()
			.purchasePrice(Money.of("0.0"))
			.sellingDetails(new SellingDetails(LocalDate.of(2026, 1, 1), Money.of("100.0")))
			.build();

		Money earning = new DeviceEarning(device, List.of()).getEarning();

		assertThat(earning).isEqualTo(Money.of("83.33"));
	}

	@Test
	void sumOfManyCentAmountsHasNoFloatingPointDrift() {
		Device device = Device.reconstitute().purchasePrice(Money.of("0.0")).build();
		List<DeviceInstalledSparePart> spareParts = Collections.nCopies(10, sparePart("0.1"));

		assertThat(new DeviceEarning(device, spareParts).getEarning()).isEqualTo(Money.of("-1.0"));
	}
}