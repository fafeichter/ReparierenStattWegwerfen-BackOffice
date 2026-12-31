package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.tags.DeviceTagsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagAdded;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagRemoved;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.NamedIdResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.NamedIdRestMapper;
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
public class DeviceTagWebSocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceTagsUseCase deviceTagsUseCase;
	private final NamedIdRestMapper mapper;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceTagAdded event) {
		NamedIdResponse tag = mapper.toResponse(deviceTagsUseCase.getTag(event.getNewDeviceTagId()));

		template.convertAndSend("/topic/devices/" + event.getDeviceId() + "/tags", tag);
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceTagRemoved event) {
		template.convertAndSend("/topic/devices/" + event.getDeviceId() + "/tags!", event.getOldDeviceTagId());
	}
}