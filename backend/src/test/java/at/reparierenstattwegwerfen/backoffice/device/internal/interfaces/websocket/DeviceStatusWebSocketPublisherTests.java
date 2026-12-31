package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.status.DeviceStatusUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.NamedIdResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.NamedIdRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 31.12.2026
 */
class DeviceStatusWebSocketPublisherTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceStatusUseCase statusUseCase = mock(DeviceStatusUseCase.class);
	private final NamedIdRestMapper mapper = mock(NamedIdRestMapper.class);
	private final DeviceStatusWebSocketPublisher publisher =
		new DeviceStatusWebSocketPublisher(template, statusUseCase, mapper);

	@Test
	void pushesTheChangedStatusToItsTopicOfTheDevice() {
		NamedIdRef status = new NamedIdRef(3, "In repair");
		NamedIdResponse response = NamedIdResponse.builder().id(3).name("In repair").build();
		when(statusUseCase.getStatus(7)).thenReturn(status);
		when(mapper.toResponse(status)).thenReturn(response);

		publisher.on(DeviceStatusChanged.builder().actor(ACTOR).deviceId(7).oldStatusId(2).newStatusId(3).build());

		verify(template).convertAndSend("/topic/devices/7/status", (Object) response);
	}
}