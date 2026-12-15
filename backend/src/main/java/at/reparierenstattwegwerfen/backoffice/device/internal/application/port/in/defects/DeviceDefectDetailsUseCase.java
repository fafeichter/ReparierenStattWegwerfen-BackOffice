package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.defects;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;


/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceDefectDetailsUseCase {

	DeviceDefectsView load(Integer deviceId);

	void update(Integer deviceId, UpdateDeviceDefectsCommand command, Actor actor);

	void confirmReportedDefect(Integer deviceId, Actor actor);
}