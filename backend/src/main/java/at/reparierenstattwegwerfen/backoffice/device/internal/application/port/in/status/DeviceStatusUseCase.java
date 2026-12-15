package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.status;

import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceStatusUseCase {

	List<NamedIdRef> getAllNonSystemStatus();

	void updateStatusOfDevice(Integer deviceId, Integer newStatusId, UserDetails actor);
}