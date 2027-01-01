package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.selling.DeviceSellingAccessoriesDetails;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.selling.DeviceSellingAccessoriesUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceAccessoriesChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceSellingAccessoriesResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceDetailsRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 01.01.2027
 */
class DeviceSellingAccessoriesWebSocketPublisherTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceSellingAccessoriesUseCase accessoriesUseCase = mock(DeviceSellingAccessoriesUseCase.class);
	private final DeviceDetailsRestMapper mapper = mock(DeviceDetailsRestMapper.class);
	private final DeviceSellingAccessoriesWebSocketPublisher publisher =
		new DeviceSellingAccessoriesWebSocketPublisher(template, accessoriesUseCase, mapper);

	@Test
	void pushesTheChangedAccessoriesToTheirTopicOfTheDevice() {
		DeviceSellingAccessoriesDetails details = DeviceSellingAccessoriesDetails.builder()
			.charger(true).chargingCable(false).originalPackaging(true)
			.build();
		DeviceSellingAccessoriesResponse response = DeviceSellingAccessoriesResponse.builder()
			.charger(true).chargingCable(false).originalPackaging(true)
			.build();
		when(accessoriesUseCase.getSellingAccessoriesForDevice(7)).thenReturn(details);
		when(mapper.toResponse(details)).thenReturn(response);

		publisher.on(DeviceAccessoriesChanged.builder()
			.actor(ACTOR).deviceId(7).charger(true).chargingCable(false).originalPackaging(true)
			.build());

		verify(template).convertAndSend("/topic/devices/7/selling/accessories", (Object) response);
	}
}