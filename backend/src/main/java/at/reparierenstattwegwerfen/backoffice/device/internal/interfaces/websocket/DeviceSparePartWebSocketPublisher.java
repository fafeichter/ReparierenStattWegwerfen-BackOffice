package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.spareparts.DeviceSparePartsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartAdded;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartDeleted;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceSparePartResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceItemsRestMapper;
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
public class DeviceSparePartWebSocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceSparePartsUseCase deviceSparePartsUseCase;
	private final DeviceItemsRestMapper mapper;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceSparePartAdded event) {
		DeviceSparePartResponse sparePart = mapper.toSparePartResponse(
			deviceSparePartsUseCase.getDeviceSparePart(event.getDeviceSparePartId()));

		template.convertAndSend("/topic/devices/" + event.getDeviceId() + "/spare-parts", sparePart);
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceSparePartDeleted event) {
		template.convertAndSend("/topic/devices/" + event.getDeviceId() + "/spare-parts!",
			event.getOldDeviceSparePartId());
	}
}