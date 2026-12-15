package at.reparierenstattwegwerfen.backoffice.device.internal.domain.earnings;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePart;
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

	public Double getEarning() {
		double purchasePrice = device.getPurchasePrice().toDouble();
		if (device.getSellingPrice() == null) {
			return purchasePrice * -1 - getSparePartsNetCost();
		} else {
			double grossDifference = device.getSellingPrice().toDouble() - purchasePrice;
			double vat = VatRate.AUSTRIA.vatPortionOfGross(grossDifference);
			double sparePartsNet = getSparePartsNetCost();

			return grossDifference - vat - sparePartsNet;
		}
	}

	private double getSparePartsNetCost() {
		return spareParts.stream()
			.mapToDouble(sparePart -> sparePart.getPriceNet().toDouble())
			.sum();
	}
}