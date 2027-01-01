package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.crossdomainevents.DeviceBuyerAssigned;
import at.reparierenstattwegwerfen.backoffice.crossdomainevents.DeviceBuyerRemoved;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.selling.DeviceSellingUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.NamedIdResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.NamedIdRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * @author Fabian Feichter
 * @since 01.01.2027
 */
@Component
@RequiredArgsConstructor
public class DeviceSellingBuyerWebSocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceSellingUseCase deviceSellingUseCase;
	private final NamedIdRestMapper mapper;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceBuyerAssigned event) {
		sendBuyer(event.getDeviceId());
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceBuyerRemoved event) {
		sendBuyer(event.getDeviceId());
	}

	private void sendBuyer(Integer deviceId) {
		NamedIdResponse buyer = mapper.toResponse(deviceSellingUseCase.getBuyer(deviceId));

		template.convertAndSend("/topic/devices/" + deviceId + "/selling/buyer", Optional.ofNullable(buyer));
	}
}