package at.reparierenstattwegwerfen.backoffice.device.internal.application.defects;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.defects.DeviceDefectDetailsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.defects.DeviceDefectsDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.defects.UpdateDeviceDefectsCommand;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceCorrectedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectConfirmed;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectNotConfirmed;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Fabian Feichter
 * @since 29.06.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceDefectDetailsService implements DeviceDefectDetailsUseCase {

	private final DeviceRepository deviceRepository;
	private final ApplicationEventPublisher events;

	@Transactional(readOnly = true)
	@Override
	public DeviceDefectsDetails load(Integer deviceId) {
		Device device = deviceRepository.getDeviceById(deviceId);

		return DeviceDefectsDetails.builder()
			.reportedDefect(device.getReportedDefect())
			.reportedDefectConfirmed(device.getReportedDefectConfirmed())
			.correctedDefect(device.getCorrectedDefect())
			.build();
	}

	@Transactional
	@Override
	public void update(Integer deviceId, UpdateDeviceDefectsCommand command, UserDetails actor) {
		Device device = deviceRepository.getDeviceById(deviceId);

		boolean reportedDefectChanged = device.changeReportedDefect(command.getReportedDefect());

		final String correctedDefect = command.getCorrectedDefect();
		boolean wasConfirmedOrUnknown = device.isReportedDefectConfirmedOrUnknown();
		boolean correctedDefectChanged = device.changeCorrectedDefect(correctedDefect);

		if (reportedDefectChanged || correctedDefectChanged) {
			deviceRepository.saveDevice(device);

			List<AbstractDeviceActivityEvent> deviceEvents = new ArrayList<>();
			if (reportedDefectChanged) {
				DeviceReportedDefectChanged reportedDefectChangedEvent = DeviceReportedDefectChanged.builder()
					.source(this)
					.actor(actor)
					.deviceId(deviceId)
					.reportedDefect(command.getReportedDefect())
					.build();
				deviceEvents.add(reportedDefectChangedEvent);
			}

			if (correctedDefectChanged) {
				if (wasConfirmedOrUnknown) {
					DeviceReportedDefectNotConfirmed reportedDefectNotConfirmedEvent = DeviceReportedDefectNotConfirmed.builder()
						.source(this)
						.actor(actor)
						.deviceId(deviceId)
						.reportedDefect(device.getReportedDefect())
						.correctedDefect(command.getCorrectedDefect())
						.build();
					deviceEvents.add(reportedDefectNotConfirmedEvent);
				}
				if (StringUtils.hasText(correctedDefect)) {
					DeviceCorrectedDefectChanged correctedDefectChangedEvent = DeviceCorrectedDefectChanged.builder()
						.source(this)
						.actor(actor)
						.deviceId(deviceId)
						.correctedDefect(correctedDefect)
						.build();
					deviceEvents.add(correctedDefectChangedEvent);
				} else {
					confirmReportedDefect(deviceId, actor);
				}
			}

			deviceEvents.forEach(events::publishEvent);
		}
	}

	@Transactional
	@Override
	public void confirmReportedDefect(Integer deviceId, UserDetails actor) {
		Device device = deviceRepository.getDeviceById(deviceId);
		device.confirmReportedDefect();

		deviceRepository.saveDevice(device);

		DeviceReportedDefectConfirmed reportedDefectConfirmedEvent = DeviceReportedDefectConfirmed.builder()
			.source(this)
			.actor(actor)
			.deviceId(deviceId)
			.reportedDefect(device.getReportedDefect())
			.build();
		events.publishEvent(reportedDefectConfirmedEvent);
	}
}