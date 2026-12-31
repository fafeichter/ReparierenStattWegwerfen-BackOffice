package at.reparierenstattwegwerfen.backoffice.device.internal.application.status;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
	private final DomainEventPublisher eventPublisher;

	@Transactional(readOnly = true)
	@Override
	public List<NamedIdRef> getAllNonSystemStatus() {
		return deviceStatusRepository.findAllNonSystem()
			.stream()
			.map(NamedIdRef::from)
			.toList();
	}

	@Transactional(readOnly = true)
	@Override
	public NamedIdRef getStatus(Integer deviceId) {
		return NamedIdRef.from(deviceStatusRepository.getById(deviceRepository.getStatusId(DeviceId.of(deviceId))));
	}

	@Transactional
	@Override
	public void updateStatusOfDevice(Integer deviceId, Integer newStatusId, Actor actor) {
		Device device = deviceRepository.getById(DeviceId.of(deviceId));

		if (!device.hasStatus(newStatusId)) {
			DeviceStatus newStatus = deviceStatusRepository.getById(newStatusId);
			device.changeStatus(newStatus, actor);

			deviceRepository.save(device);
			eventPublisher.publishEventsOf(device);
		}
	}
}