package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingDetailsChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingService;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceSellingDetailsDto;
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
public class DeviceSellingWebsocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceSellingService deviceSellingService;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceSellingDetailsChanged event) {
		Integer deviceId = event.getDeviceId();
		DeviceSellingDetailsDto deviceSellingDetails = deviceSellingService.getDeviceSellingDetails(deviceId);

		template.convertAndSend("/topic/devices/" + deviceId + "/selling", deviceSellingDetails);
	}
}