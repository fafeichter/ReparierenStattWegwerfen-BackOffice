package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.search.DeviceSearchUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.creation.DeviceCreated;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceOrderedResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceSearchRestMapper;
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
	private final DeviceSearchUseCase deviceSearchUseCase;
	private final DeviceSearchRestMapper mapper;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceCreated event) {
		DeviceOrderedResponse deviceOrdered = mapper.toOrderedResponse(
			deviceSearchUseCase.getDeviceOrdered(event.getDeviceId()));

		template.convertAndSend("/topic/devices/ordered", deviceOrdered);
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceStatusChanged event) {
		if (event.getOldStatusId() != null && event.getOldStatusId() == 1) {
			template.convertAndSend("/topic/devices/ordered!", event.getDeviceId());
		}
	}
}