package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.creation.DeviceCreated;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.search.DeviceSearchService;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceOrderedDto;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 14.12.2026
 */
@Component
@RequiredArgsConstructor
public class DeviceOrderedWebsocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceRepository deviceRepository;
	private final DeviceSearchService deviceSearchService;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceCreated event) {
		Device device = deviceRepository.getDeviceById(event.getDeviceId());
		DeviceOrderedDto deviceOrdered = deviceSearchService.getDeviceOrdered(device);

		template.convertAndSend("/topic/devices/ordered", deviceOrdered);
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceStatusChanged event) {
		if (event.getOldStatusId() != null && event.getOldStatusId() == 1) {
			template.convertAndSend("/topic/devices/ordered!", event.getDeviceId());
		}
	}
}