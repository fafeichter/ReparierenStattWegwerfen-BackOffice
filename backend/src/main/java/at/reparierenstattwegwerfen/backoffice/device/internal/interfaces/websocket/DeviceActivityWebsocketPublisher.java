package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.activity.DeviceActivitySummary;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.activity.DeviceActivityUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityCreated;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceActivityResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceActivityRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 08.12.2026
 */
@Component
@RequiredArgsConstructor
public class DeviceActivityWebsocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceActivityUseCase deviceActivityUseCase;
	private final DeviceActivityRestMapper mapper;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceActivityCreated event) {
		DeviceActivitySummary activity = deviceActivityUseCase.getActivity(event.getDeviceActivityId());
		DeviceActivityResponse response = mapper.toResponse(activity);

		template.convertAndSend("/topic/devices/" + activity.getDeviceId() + "/activities", response);
	}
}