package at.reparierenstattwegwerfen.backoffice.device.internal.domain.earnings;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePart;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 31.10.2026
 */
@RequiredArgsConstructor
public class DeviceEarning {

	private final Device device;
	private final List<DeviceInstalledSparePart> spareParts;

	public Money getEarning() {
		Money purchasePrice = device.getPurchasePrice();
		Money sparePartsNet = getSparePartsNetCost();
		Money sellingPrice = device.getSellingPrice();
		if (sellingPrice == null) {
			return Money.ZERO.subtract(purchasePrice).subtract(sparePartsNet);
		}

		Money grossDifference = sellingPrice.subtract(purchasePrice);
		Money vat = VatRate.AUSTRIA.vatPortionOfGross(grossDifference);

		return grossDifference.subtract(vat).subtract(sparePartsNet);
	}

	private Money getSparePartsNetCost() {
		return spareParts.stream()
			.map(DeviceInstalledSparePart::getPriceNet)
			.reduce(Money.ZERO, Money::add);
	}
}