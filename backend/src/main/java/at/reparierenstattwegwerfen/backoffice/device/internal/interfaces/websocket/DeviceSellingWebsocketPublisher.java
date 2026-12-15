package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.DeviceSellingUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingDetailsChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceSellingDetailsResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceDetailsRestMapper;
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
	private final DeviceSellingUseCase deviceSellingUseCase;
	private final DeviceDetailsRestMapper mapper;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceSellingDetailsChanged event) {
		Integer deviceId = event.getDeviceId();
		DeviceSellingDetailsResponse deviceSellingDetails = mapper.toResponse(
			deviceSellingUseCase.getDeviceSellingDetails(deviceId));

		template.convertAndSend("/topic/devices/" + deviceId + "/selling", deviceSellingDetails);
	}
}