package at.reparierenstattwegwerfen.backoffice.device.internal.application.status;

import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode.ARCHIVED;

/**
 * @author Fabian Feichter
 * @since 18.09.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceArchivalService {

	private final DeviceRepository deviceRepository;
	private final DeviceStatusRepository deviceStatusRepository;
	private final DomainEventPublisher eventPublisher;

	@Transactional
	public void archiveSoldDevices() {
		List<Device> devicesToArchive = deviceRepository.findAllToArchive();

		if (!devicesToArchive.isEmpty()) {
			DeviceStatus archivedStatus = deviceStatusRepository.getByCode(ARCHIVED);

			devicesToArchive.forEach(device -> {
				device.archive(archivedStatus);
				deviceRepository.save(device);
				eventPublisher.publishEventsOf(device);
			});
		}
	}
}