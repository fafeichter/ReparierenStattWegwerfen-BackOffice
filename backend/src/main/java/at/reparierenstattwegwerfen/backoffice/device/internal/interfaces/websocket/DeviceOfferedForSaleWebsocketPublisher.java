package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.search.DeviceSearchService;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceOfferedForSale;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceOfferedForSaleDto;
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
public class DeviceOfferedForSaleWebsocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceRepository deviceRepository;
	private final DeviceSearchService deviceSearchService;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceOfferedForSale event) {
		Device device = deviceRepository.getDeviceById(event.getDeviceId());
		DeviceOfferedForSaleDto deviceOfferedForSale = deviceSearchService.getDeviceOfferedForSale(device);

		template.convertAndSend("/topic/devices/offered-for-sale", deviceOfferedForSale);
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceStatusChanged event) {
        if (event.getOldStatusId() != null && event.getOldStatusId() == 5) {
			template.convertAndSend("/topic/devices/offered-for-sale!", event.getDeviceId());
		}
	}
}