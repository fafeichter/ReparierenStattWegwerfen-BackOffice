package at.reparierenstattwegwerfen.backoffice.device.internal.domain.earnings;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.SellingDetails;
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

	public Money getTotalCost() {
		return device.getPurchasePrice().add(getSparePartsNetCost());
	}

	public Money getEarning() {
		SellingDetails sellingDetails = device.getSellingDetails();
		Money sellingPrice = sellingDetails.getPrice();
		if (sellingPrice == null) {
			return getTotalCost().negate();
		}

		Money grossMargin = sellingPrice.subtract(device.getPurchasePrice());
		Money vat = VatRate.AUSTRIA.vatPortionOfMargin(grossMargin);

		return grossMargin.subtract(vat).subtract(getSparePartsNetCost());
	}

	private Money getSparePartsNetCost() {
		return spareParts.stream()
			.map(DeviceInstalledSparePart::getPriceNet)
			.reduce(Money.ZERO, Money::add);
	}
}