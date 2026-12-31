package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.status.DeviceStatusUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.NamedIdResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.NamedIdRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 31.12.2026
 */
@Component
@RequiredArgsConstructor
public class DeviceStatusWebSocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceStatusUseCase deviceStatusUseCase;
	private final NamedIdRestMapper mapper;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceStatusChanged event) {
		Integer deviceId = event.getDeviceId();
		NamedIdResponse status = mapper.toResponse(deviceStatusUseCase.getStatus(deviceId));

		template.convertAndSend("/topic/devices/" + deviceId + "/status", status);
	}
}