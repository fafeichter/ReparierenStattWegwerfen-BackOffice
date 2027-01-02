package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.search.DeviceSearchUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceOfferedForSale;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceOfferedForSaleResponse;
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
public class DeviceOfferedForSaleWebSocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceSearchUseCase deviceSearchUseCase;
	private final DeviceSearchRestMapper mapper;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceOfferedForSale event) {
		DeviceOfferedForSaleResponse deviceOfferedForSale = mapper.toOfferedForSaleResponse(
			deviceSearchUseCase.getDeviceOfferedForSale(event.getDeviceId()));

		template.convertAndSend("/topic/devices/offered-for-sale", deviceOfferedForSale);
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceStatusChanged event) {
		if (deviceSearchUseCase.isNoLongerOfferedForSale(event.getOldStatusId(), event.getNewStatusId())) {
			template.convertAndSend("/topic/devices/offered-for-sale!", event.getDeviceId());
		}
	}
}