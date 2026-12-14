package at.reparierenstattwegwerfen.backoffice.device.internal.domain.creation;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import lombok.Getter;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * @author Fabian Feichter
 * @since 02.07.2026
 */
@Getter
public class DeviceCreated extends DeviceStatusChanged {

	public DeviceCreated(Object source, UserDetails actor, Integer deviceId) {
		this(source, actor, deviceId, null);
	}

	public DeviceCreated(Object source, UserDetails actor, Integer deviceId, Integer oldStatusId) {
		super(source, actor, deviceId, oldStatusId, 1);
	}
}