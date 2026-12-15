package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.selling.DeviceSellingInvoiceUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingInvoiceNumberAssigned;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 04.12.2026
 */
@Component
@RequiredArgsConstructor
public class DeviceSellingInvoiceNumberWebsocketPublisher {

	private final SimpMessagingTemplate template;
	private final DeviceSellingInvoiceUseCase deviceSellingInvoiceUseCase;

	@ApplicationModuleListener(readOnlyTransaction = true)
	void on(DeviceSellingInvoiceNumberAssigned event) {
		Integer deviceId = event.getDeviceId();
		Integer invoiceNumber = deviceSellingInvoiceUseCase.getDeviceSellingInvoiceNumber(deviceId);

		template.convertAndSend("/topic/devices/" + deviceId + "/selling/invoice/number", invoiceNumber);
	}
}