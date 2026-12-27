package at.reparierenstattwegwerfen.backoffice.device.internal.application.status;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode.ARCHIVED;

/**
 * @author Fabian Feichter
 * @since 18.09.2026
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeviceArchivalService {

	static final Period ARCHIVE_SOLD_DEVICES_AFTER = Period.ofYears(1);

	private final DeviceRepository deviceRepository;
	private final DeviceStatusRepository deviceStatusRepository;
	private final DomainEventPublisher eventPublisher;
	private final TransactionTemplate transactionTemplate;

	public int archiveSoldDevices() {
		return archiveDevicesSoldBefore(LocalDate.now().minus(ARCHIVE_SOLD_DEVICES_AFTER));
	}

	int archiveDevicesSoldBefore(LocalDate soldBefore) {
		List<DeviceId> deviceIds = transactionTemplate.execute(_ -> deviceRepository.findIdsToArchive(soldBefore));

		if (deviceIds == null || deviceIds.isEmpty()) {
			return 0;
		}

		int archived = 0;
		for (DeviceId deviceId : deviceIds) {
			try {
				transactionTemplate.executeWithoutResult(_ -> archive(deviceId));
				archived++;
			} catch (RuntimeException exception) {
				log.error("Could not archive device {}", deviceId, exception);
			}
		}
		log.debug("Archived {} of {} devices sold before {}", archived, deviceIds.size(), soldBefore);

		return archived;
	}

	private void archive(DeviceId deviceId) {
		Device device = deviceRepository.getById(deviceId);
		device.archive(deviceStatusRepository.getByCode(ARCHIVED));

		deviceRepository.save(device);
		eventPublisher.publishEventsOf(device);
	}
}