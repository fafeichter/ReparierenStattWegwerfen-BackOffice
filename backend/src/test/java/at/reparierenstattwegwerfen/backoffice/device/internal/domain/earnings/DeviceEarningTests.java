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

	private static Device sold(String purchasePrice, String sellingPrice) {
		return Device.reconstitute()
			.purchasePrice(Money.of(purchasePrice))
			.sellingDetails(new SellingDetails(LocalDate.of(2026, 1, 1), Money.of(sellingPrice)))
			.build();
	}

	@Test
	void unsoldDeviceEarningIsNegativePurchasePriceMinusSpareParts() {
		Device device = Device.reconstitute().purchasePrice(Money.of("100.0")).build();

		Money earning = new DeviceEarning(device, List.of(sparePart("10.5"), sparePart("4.25"))).getEarning();

		assertThat(earning).isEqualTo(Money.of("-114.75"));
	}

	@Test
	void totalCostIsPurchasePricePlusSpareParts() {
		List<DeviceInstalledSparePart> spareParts = List.of(sparePart("10.5"), sparePart("4.25"));

		assertThat(new DeviceEarning(sold("100.0", "250.0"), spareParts).getTotalCost()).isEqualTo(Money.of("114.75"));
		assertThat(new DeviceEarning(sold("100.0", "250.0"), List.of()).getTotalCost()).isEqualTo(Money.of("100.0"));
	}

	@Test
	void soldDeviceEarningDeductsVatAndSpareParts() {
		Money earning = new DeviceEarning(sold("100.0", "250.0"), List.of(sparePart("20.0"))).getEarning();

		assertThat(earning).isEqualTo(Money.of("105.0"));
	}

	@Test
	void vatIsRoundedToCentsAndEarningStaysExact() {
		Money earning = new DeviceEarning(sold("0.0", "100.0"), List.of()).getEarning();

		assertThat(earning).isEqualTo(Money.of("83.33"));
	}

	@Test
	void sellingAtALossYieldsNoVatCredit() {
		Money earning = new DeviceEarning(sold("300.0", "180.0"), List.of(sparePart("15.0"))).getEarning();

		assertThat(earning).isEqualTo(Money.of("-135.0"));
	}

	@Test
	void sellingAtCostYieldsNoVat() {
		Money earning = new DeviceEarning(sold("200.0", "200.0"), List.of()).getEarning();

		assertThat(earning).isEqualTo(Money.ZERO);
	}

	@Test
	void sumOfManyCentAmountsHasNoFloatingPointDrift() {
		Device device = Device.reconstitute().purchasePrice(Money.of("0.0")).build();
		List<DeviceInstalledSparePart> spareParts = Collections.nCopies(10, sparePart("0.1"));

		assertThat(new DeviceEarning(device, spareParts).getEarning()).isEqualTo(Money.of("-1.0"));
	}
}