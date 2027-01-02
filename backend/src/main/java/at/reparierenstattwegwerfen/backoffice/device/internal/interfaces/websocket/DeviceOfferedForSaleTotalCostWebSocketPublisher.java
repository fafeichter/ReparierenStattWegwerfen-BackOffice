package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.search.DeviceSearchUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartAdded;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartDeleted;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 02.01.2027
 */
@Component
@RequiredArgsConstructor
public class DeviceOfferedForSaleTotalCostWebSocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceSearchUseCase deviceSearchUseCase;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceStatusChanged event) {
		if (deviceSearchUseCase.isNoLongerOfferedForSale(event.getOldStatusId(), event.getNewStatusId())) {
			sendTotalCost();
		} else {
			sendTotalCostIfListed(event.getDeviceId());
		}
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceSparePartAdded event) {
		sendTotalCostIfListed(event.getDeviceId());
	}

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceSparePartDeleted event) {
		sendTotalCostIfListed(event.getDeviceId());
	}

	private void sendTotalCostIfListed(Integer deviceId) {
		if (deviceSearchUseCase.isDeviceOfferedForSale(deviceId)) {
			sendTotalCost();
		}
	}

	private void sendTotalCost() {
		template.convertAndSend("/topic/devices/offered-for-sale/total-cost", deviceSearchUseCase.getTotalCostOfDevicesOfferedForSale());
	}
}