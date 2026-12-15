package at.reparierenstattwegwerfen.backoffice.device.internal.domain.status;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.creation.DeviceCreated;
import lombok.Builder;
import lombok.Getter;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * @author Fabian Feichter
 * @since 02.07.2026
 */
@Getter
public class DeviceStatusChanged extends AbstractDeviceActivityEvent {

	private final Integer oldStatusId;
	private final Integer newStatusId;

	protected DeviceStatusChanged(Object source, UserDetails actor, Integer deviceId, Integer oldStatusId, Integer newStatusId) {
		super(source, deviceId, actor);
		this.oldStatusId = oldStatusId;
		this.newStatusId = newStatusId;
	}

	@Builder
	public static DeviceStatusChanged of(Object source, UserDetails actor, Integer deviceId, Integer oldStatusId, Integer newStatusId) {
		return switch (newStatusId) {
			case DeviceStatus.ID_CREATED -> new DeviceCreated(source, actor, deviceId, oldStatusId);
			case DeviceStatus.ID_ARRIVED -> new DeviceArrived(source, actor, deviceId, oldStatusId);
			case DeviceStatus.ID_IN_REPAIR -> new DeviceInRepair(source, actor, deviceId, oldStatusId);
			case DeviceStatus.ID_REPAIRED -> new DeviceRepaired(source, actor, deviceId, oldStatusId);
			case DeviceStatus.ID_OFFERED_FOR_SALE -> new DeviceOfferedForSale(source, actor, deviceId, oldStatusId);
			case DeviceStatus.ID_SOLD -> new DeviceSold(source, actor, deviceId, oldStatusId);
			default -> new DeviceStatusChanged(source, actor, deviceId, oldStatusId, newStatusId);
		};
	}
}