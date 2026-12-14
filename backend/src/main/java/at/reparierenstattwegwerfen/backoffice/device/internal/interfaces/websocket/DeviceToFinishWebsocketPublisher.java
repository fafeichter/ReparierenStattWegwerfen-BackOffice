package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.search.DeviceSearchService;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.*;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceToFinishDto;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Set;

/**
 * @author Fabian Feichter
 * @since 14.12.2026
 */
@Component
@RequiredArgsConstructor
public class DeviceToFinishWebsocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceRepository deviceRepository;
	private final DeviceSearchService deviceSearchService;

	@Async
	@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
	@TransactionalEventListener({
		DeviceArrived.class,
		DeviceInRepair.class,
		DeviceRepaired.class
	})
	void on(DeviceStatusChanged event) {
		Device device = deviceRepository.getDeviceById(event.getDeviceId());
		DeviceToFinishDto deviceToFinish = deviceSearchService.getDeviceToFinish(device);

		template.convertAndSend("/topic/devices/to-finish", deviceToFinish);
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void sendDeviceNotToFinishAnymoreUpdate(DeviceStatusChanged event) {
		Set<Integer> toFinishStatusIds = DeviceStatus.getToFinishStatusIds();

		if (event.getOldStatusId() != null && toFinishStatusIds.contains(event.getOldStatusId()) &&
			!toFinishStatusIds.contains(event.getNewStatusId())) {
			template.convertAndSend("/topic/devices/to-finish!", event.getDeviceId());
		}
	}
}