package at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

/**
 * @author Fabian Feichter
 * @since 20.09.2026
 */
@Getter
public class DeviceSellingDateChanged extends AbstractDeviceActivityEvent {

	private final LocalDate sellingDate;

	@Builder
	public DeviceSellingDateChanged(Actor actor, Integer deviceId, LocalDate sellingDate) {
		super(deviceId, actor);
		this.sellingDate = sellingDate;
	}
}