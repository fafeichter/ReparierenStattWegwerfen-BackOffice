package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.selling.DeviceSellingInvoiceUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingInvoiceNumberAssigned;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class DeviceSellingInvoiceNumberWebSocketPublisherTests {

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceSellingInvoiceUseCase invoiceUseCase = mock(DeviceSellingInvoiceUseCase.class);
	private final DeviceSellingInvoiceNumberWebSocketPublisher publisher =
		new DeviceSellingInvoiceNumberWebSocketPublisher(template, invoiceUseCase);

	@Test
	void pushesTheAssignedInvoiceNumberToTheInvoiceNumberTopicOfTheDevice() {
		when(invoiceUseCase.getDeviceSellingInvoiceNumber(7)).thenReturn(2026001);

		publisher.on(DeviceSellingInvoiceNumberAssigned.builder()
			.actor(Actor.of("tester")).deviceId(7).invoiceNumber(2026001).build());

		verify(template).convertAndSend("/topic/devices/7/selling/invoice/number", (Object) 2026001);
	}
}