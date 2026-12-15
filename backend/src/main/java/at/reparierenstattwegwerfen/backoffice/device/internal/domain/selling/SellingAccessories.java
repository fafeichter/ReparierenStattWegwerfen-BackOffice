package at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling;

import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
public class SellingAccessories {
	Boolean charger;
	Boolean chargingCable;
	Boolean originalPackaging;

	public static SellingAccessories none() {
		return new SellingAccessories(null, null, null);
	}
}