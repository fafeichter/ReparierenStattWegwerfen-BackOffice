package at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

/**
 * @author Fabian Feichter
 * @since 30.10.2026
 */
@Getter
public class DeviceSellingPriceChanged extends AbstractDeviceActivityEvent {

	private final BigDecimal sellingPrice;

	@Builder
	public DeviceSellingPriceChanged(Actor actor, Integer deviceId, BigDecimal sellingPrice) {
		super(deviceId, actor);
		this.sellingPrice = sellingPrice;
	}
}