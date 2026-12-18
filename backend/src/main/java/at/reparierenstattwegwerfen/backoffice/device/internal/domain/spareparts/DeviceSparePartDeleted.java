package at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

/**
 * @author Fabian Feichter
 * @since 25.09.2026
 */
@Getter
public class DeviceSparePartDeleted extends AbstractDeviceActivityEvent {

	private final Integer oldDeviceSparePartId;
	private final String oldDeviceSparePartName;
	private final BigDecimal oldDeviceSparePartPriceNetto;

	@Builder
	public DeviceSparePartDeleted(Actor actor, Integer deviceId, Integer oldDeviceSparePartId,
								  String oldDeviceSparePartName, BigDecimal oldDeviceSparePartPriceNetto) {
		super(deviceId, actor);
		this.oldDeviceSparePartId = oldDeviceSparePartId;
		this.oldDeviceSparePartName = oldDeviceSparePartName;
		this.oldDeviceSparePartPriceNetto = oldDeviceSparePartPriceNetto;
	}
}