package at.reparierenstattwegwerfen.backoffice.device.internal.application.defects;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceDefectDetailsService implements DeviceDefectDetailsUseCase {

	private final DeviceRepository deviceRepository;
	private final DomainEventPublisher eventPublisher;

	@Transactional(readOnly = true)
	@Override
	public DeviceDefectsDetails load(Integer deviceId) {
		Device device = deviceRepository.getById(deviceId);

		return DeviceDefectsDetails.builder()
			.reportedDefect(device.getReportedDefect())
			.reportedDefectConfirmed(device.getDefectConfirmation().toBoolean())
			.correctedDefect(device.getCorrectedDefect())
			.build();
	}

	@Transactional
	@Override
	public void update(Integer deviceId, UpdateDeviceDefectsCommand command, Actor actor) {
		Device device = deviceRepository.getById(deviceId);

		if (device.updateDefects(command.getReportedDefect(), command.getCorrectedDefect(), actor)) {
			deviceRepository.save(device);
			eventPublisher.publishEventsOf(device);
		}
	}

	@Transactional
	@Override
	public void confirmReportedDefect(Integer deviceId, Actor actor) {
		Device device = deviceRepository.getById(deviceId);
		device.confirmReportedDefect(actor);

		deviceRepository.save(device);
		eventPublisher.publishEventsOf(device);
	}
}