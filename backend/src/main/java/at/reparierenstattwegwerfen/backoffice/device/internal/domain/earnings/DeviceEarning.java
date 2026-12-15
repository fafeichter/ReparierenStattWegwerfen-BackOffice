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

	private static final double VAT_PERCENT = 20;
	private static final double GROSS_PERCENT = 120;

	private final Device device;
	private final List<DeviceInstalledSparePart> spareParts;

	public Double getEarning() {
		if (device.getSellingPrice() == null) {
			return device.getPurchasePrice() * -1 - getSparePartsNettoCost();
		} else {
			double rohDifferenz = device.getSellingPrice() - device.getPurchasePrice();
			double ust = rohDifferenz * VAT_PERCENT / GROSS_PERCENT;
			double sparePartsNetto = getSparePartsNettoCost();

			return rohDifferenz - ust - sparePartsNetto;
		}
	}

	private double getSparePartsNettoCost() {
		return spareParts.stream()
			.mapToDouble(DeviceInstalledSparePart::getPriceNetto)
			.sum();
	}
}