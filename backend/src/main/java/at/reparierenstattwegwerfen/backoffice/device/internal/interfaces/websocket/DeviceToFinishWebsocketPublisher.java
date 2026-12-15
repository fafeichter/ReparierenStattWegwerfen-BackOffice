package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.search.DeviceSearchUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceArrived;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceInRepair;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceRepaired;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceToFinishResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceSearchRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * @author Fabian Feichter
 * @since 14.12.2026
 */
@Component
@RequiredArgsConstructor
public class DeviceToFinishWebsocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceSearchUseCase deviceSearchUseCase;
	private final DeviceSearchRestMapper mapper;

	@Async
	@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
	@TransactionalEventListener({
		DeviceArrived.class,
		DeviceInRepair.class,
		DeviceRepaired.class
	})
	void on(DeviceStatusChanged event) {
		DeviceToFinishResponse deviceToFinish = mapper.toToFinishResponse(
			deviceSearchUseCase.getDeviceToFinish(event.getDeviceId()));

		template.convertAndSend("/topic/devices/to-finish", deviceToFinish);
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void sendDeviceNotToFinishAnymoreUpdate(DeviceStatusChanged event) {
		if (deviceSearchUseCase.hasLeftToFinish(event.getOldStatusId(), event.getNewStatusId())) {
			template.convertAndSend("/topic/devices/to-finish!", event.getDeviceId());
		}
	}
}