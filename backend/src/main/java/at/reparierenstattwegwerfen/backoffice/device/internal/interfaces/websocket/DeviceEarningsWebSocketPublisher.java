package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.earnings.DeviceEarningsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.AbstractDeviceActivityEvent;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingPriceChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartAdded;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartDeleted;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

import java.math.BigDecimal;

/**
 * @author Fabian Feichter
 * @since 09.12.2026
 */
@Component
@RequiredArgsConstructor
public class DeviceEarningsWebSocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceEarningsUseCase deviceEarningsUseCase;

	@Async
	@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
	@TransactionalEventListener({
		DeviceSparePartAdded.class,
		DeviceSparePartDeleted.class,
		DeviceSellingPriceChanged.class
	})
	void on(AbstractDeviceActivityEvent event) {
		Integer deviceId = event.getDeviceId();
		BigDecimal deviceEarnings = deviceEarningsUseCase.getDeviceEarnings(deviceId);

		template.convertAndSend("/topic/devices/" + deviceId + "/earnings", deviceEarnings);
	}
}