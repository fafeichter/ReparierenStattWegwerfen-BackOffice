package at.reparierenstattwegwerfen.backoffice.device.internal.domain.status;

import lombok.Getter;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * @author Fabian Feichter
 * @since 14.12.2026
 */
@Getter
public class DeviceOfferedForSale extends DeviceStatusChanged {

	public DeviceOfferedForSale(Object source, UserDetails actor, Integer deviceId, Integer oldStatusId) {
		super(source, actor, deviceId, oldStatusId, 5);
	}
}