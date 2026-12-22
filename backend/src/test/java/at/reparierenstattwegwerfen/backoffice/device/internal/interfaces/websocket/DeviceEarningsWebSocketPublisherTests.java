package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.earnings.DeviceEarningsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingPriceChanged;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.math.BigDecimal;

import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class DeviceEarningsWebSocketPublisherTests {

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceEarningsUseCase earningsUseCase = mock(DeviceEarningsUseCase.class);
	private final DeviceEarningsWebSocketPublisher publisher =
		new DeviceEarningsWebSocketPublisher(template, earningsUseCase);

	@Test
	void pushesTheCurrentEarningsToTheEarningsTopicOfTheDevice() {
		when(earningsUseCase.getDeviceEarnings(7)).thenReturn(new BigDecimal("125.50"));

		publisher.on(DeviceSellingPriceChanged.builder()
			.actor(Actor.of("tester")).deviceId(7).sellingPrice(BigDecimal.TEN).build());

		verify(template).convertAndSend("/topic/devices/7/earnings", (Object) new BigDecimal("125.50"));
	}
}