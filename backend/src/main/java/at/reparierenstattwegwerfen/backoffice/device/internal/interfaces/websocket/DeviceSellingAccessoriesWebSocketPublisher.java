package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.selling.DeviceSellingAccessoriesUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceAccessoriesChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceSellingAccessoriesResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceDetailsRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 01.01.2027
 */
@Component
@RequiredArgsConstructor
public class DeviceSellingAccessoriesWebSocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceSellingAccessoriesUseCase deviceSellingAccessoriesUseCase;
	private final DeviceDetailsRestMapper mapper;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceAccessoriesChanged event) {
		Integer deviceId = event.getDeviceId();
		DeviceSellingAccessoriesResponse accessories = mapper.toResponse(
			deviceSellingAccessoriesUseCase.getSellingAccessoriesForDevice(deviceId));

		template.convertAndSend("/topic/devices/" + deviceId + "/selling/accessories", accessories);
	}
}