package at.reparierenstattwegwerfen.backoffice.device.internal.application.status;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.SystemUser;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 18.09.2026
 */
@Service
@RequiredArgsConstructor
public class DeviceArchivalService {

	private final DeviceRepository deviceRepository;
	private final ApplicationEventPublisher events;

	@Transactional
	public void archiveSoldDevices() {
		List<Device> devicesToArchive = deviceRepository.findDevicesToArchive();

		if (!devicesToArchive.isEmpty()) {
			deviceRepository.archiveSoldDevices(devicesToArchive.stream().map(Device::getId).toList());

			UserDetails systemUser = SystemUser.get();
			devicesToArchive.forEach(device -> {
				DeviceStatusChanged deviceStatusChangedEvent = DeviceStatusChanged.builder()
					.source(this)
					.actor(systemUser)
					.deviceId(device.getId())
					.oldStatusId(device.getStatusId())
					.newStatusId(DeviceStatus.ID_ARCHIVED)
					.build();
				events.publishEvent(deviceStatusChangedEvent);
			});
		}
	}
}