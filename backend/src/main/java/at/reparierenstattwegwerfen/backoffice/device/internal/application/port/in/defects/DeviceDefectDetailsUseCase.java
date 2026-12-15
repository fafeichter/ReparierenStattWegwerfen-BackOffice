package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.defects;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceDefectDetailsUseCase {

	DeviceDefectsDetails load(Integer deviceId);

	void update(Integer deviceId, UpdateDeviceDefectsCommand command, UserDetails actor);

	void confirmReportedDefect(Integer deviceId, UserDetails actor);
}