package at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 30.10.2026
 */
@Getter
public class DeviceSellingPriceChanged extends AbstractDeviceActivityEvent {

	private final Double sellingPrice;

	@Builder
	public DeviceSellingPriceChanged(Actor actor, Integer deviceId, Double sellingPrice) {
		super(deviceId, actor);
		this.sellingPrice = sellingPrice;
	}
}