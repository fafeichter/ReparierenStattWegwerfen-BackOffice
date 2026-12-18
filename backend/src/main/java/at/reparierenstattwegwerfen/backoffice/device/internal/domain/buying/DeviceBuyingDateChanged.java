package at.reparierenstattwegwerfen.backoffice.device.internal.domain.buying;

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
public class DeviceBuyingDateChanged extends AbstractDeviceActivityEvent {

	private final LocalDate buyingDate;

	@Builder
	public DeviceBuyingDateChanged(Actor actor, Integer deviceId, LocalDate buyingDate) {
		super(deviceId, actor);
		this.buyingDate = buyingDate;
	}
}