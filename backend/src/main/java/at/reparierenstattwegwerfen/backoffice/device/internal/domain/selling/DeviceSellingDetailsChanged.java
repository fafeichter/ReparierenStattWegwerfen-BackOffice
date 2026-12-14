package at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.AbstractDeviceActivityEvent;
import lombok.Builder;
import lombok.Getter;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * @author Fabian Feichter
 * @since 14.12.2026
 */
@Getter
public class DeviceSellingDetailsChanged extends AbstractDeviceActivityEvent {

	@Builder
	public DeviceSellingDetailsChanged(Object source, UserDetails actor, Integer deviceId) {
		super(source, deviceId, actor);
	}
}