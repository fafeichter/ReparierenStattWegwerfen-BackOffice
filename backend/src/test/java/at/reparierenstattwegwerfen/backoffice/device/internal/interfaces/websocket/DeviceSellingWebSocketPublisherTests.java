package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.selling.DeviceSellingDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.selling.DeviceSellingUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingDetailsChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceSellingDetailsResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceDetailsRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class DeviceSellingWebSocketPublisherTests {

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceSellingUseCase sellingUseCase = mock(DeviceSellingUseCase.class);
	private final DeviceDetailsRestMapper mapper = mock(DeviceDetailsRestMapper.class);
	private final DeviceSellingWebSocketPublisher publisher =
		new DeviceSellingWebSocketPublisher(template, sellingUseCase, mapper);

	@Test
	void pushesTheChangedSellingDetailsToTheSellingTopicOfTheDevice() {
		DeviceSellingDetails details = mock(DeviceSellingDetails.class);
		DeviceSellingDetailsResponse response = mock(DeviceSellingDetailsResponse.class);
		when(sellingUseCase.getDeviceSellingDetails(7)).thenReturn(details);
		when(mapper.toResponse(details)).thenReturn(response);

		publisher.on(DeviceSellingDetailsChanged.builder().actor(Actor.of("tester")).deviceId(7).build());

		verify(template).convertAndSend("/topic/devices/7/selling", (Object) response);
	}
}