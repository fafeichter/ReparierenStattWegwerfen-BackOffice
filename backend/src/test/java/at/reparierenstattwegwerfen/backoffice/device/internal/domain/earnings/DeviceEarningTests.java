package at.reparierenstattwegwerfen.backoffice.device.internal.domain.earnings;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.SellingDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePart;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class DeviceEarningTests {

	private static DeviceInstalledSparePart sparePart(double price) {
		return DeviceInstalledSparePart.reconstitute().priceNet(Money.of(price)).build();
	}

	@Test
	void unsoldDeviceEarningIsNegativePurchasePriceMinusSpareParts() {
		Device device = Device.reconstitute().purchasePrice(Money.of(100.0)).build();

		Double earning = new DeviceEarning(device, List.of(sparePart(10.5), sparePart(4.25))).getEarning();

		assertThat(earning).isEqualTo(100.0 * -1 - (10.5 + 4.25));
	}

	@Test
	void soldDeviceEarningDeductsVatAndSpareParts() {
		Device device = Device.reconstitute()
			.purchasePrice(Money.of(100.0))
			.sellingDetails(new SellingDetails(LocalDate.of(2026, 1, 1), Money.of(250.0)))
			.build();

		Double earning = new DeviceEarning(device, List.of(sparePart(20.0))).getEarning();

		double gross = 250.0 - 100.0;
		double vat = gross * 20 / 120;
		assertThat(earning).isEqualTo(gross - vat - 20.0);
	}
}