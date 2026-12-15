package at.reparierenstattwegwerfen.backoffice.device.internal.application.status;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.status.DeviceStatusUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusRepository;
import at.reparierenstattwegwerfen.backoffice.sharedapi.NamedIdRef;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Fabian Feichter
 * @since 06.07.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceStatusService implements DeviceStatusUseCase {

	private final DeviceRepository deviceRepository;
	private final DeviceStatusRepository deviceStatusRepository;
	private final ApplicationEventPublisher events;

	@Transactional(readOnly = true)
	@Override
	public List<NamedIdRef> getAllNonSystemStatus() {
		return deviceStatusRepository.getAllNonSystemStatus()
			.stream()
			.map(NamedIdRef::from)
			.toList();
	}

	@Transactional
	@Override
	public void updateStatusOfDevice(Integer deviceId, Integer newStatusId, UserDetails actor) {
		Device device = deviceRepository.getDeviceById(deviceId);
		Integer oldStatusId = device.getStatusId();

		if (!newStatusId.equals(oldStatusId)) {
			device.changeStatus(deviceStatusRepository.getDeviceStatusById(newStatusId), LocalDateTime.now());
			deviceRepository.saveDevice(device);

			DeviceStatusChanged deviceStatusChangedEvent = DeviceStatusChanged.builder()
				.source(this)
				.actor(actor)
				.deviceId(deviceId)
				.oldStatusId(oldStatusId)
				.newStatusId(newStatusId)
				.build();
			events.publishEvent(deviceStatusChangedEvent);
		}
	}

	@TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
	public void setDeviceStatusDate(DeviceStatusChanged event) {
		Device device = deviceRepository.getDeviceById(event.getDeviceId());
		device.setStatusDate(event.getExactTimestamp());

		deviceRepository.saveDevice(device);
	}
}