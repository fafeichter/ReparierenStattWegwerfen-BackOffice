package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.search.DeviceOrderedSummary;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.search.DeviceSearchUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceCreated;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceOrderedResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceSearchRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class DeviceOrderedWebSocketPublisherTests {

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceSearchUseCase searchUseCase = mock(DeviceSearchUseCase.class);
	private final DeviceSearchRestMapper mapper = mock(DeviceSearchRestMapper.class);
	private final DeviceOrderedWebSocketPublisher publisher =
		new DeviceOrderedWebSocketPublisher(template, searchUseCase, mapper);

	@Test
	void pushesTheNewDeviceToTheOrderedTopic() {
		DeviceOrderedSummary summary = mock(DeviceOrderedSummary.class);
		DeviceOrderedResponse response = mock(DeviceOrderedResponse.class);
		when(searchUseCase.getDeviceOrdered(7)).thenReturn(summary);
		when(mapper.toOrderedResponse(summary)).thenReturn(response);

		publisher.on(new DeviceCreated(Actor.of("tester"), 7, null, 1));

		verify(template).convertAndSend("/topic/devices/ordered", (Object) response);
	}

	@Test
	void announcesDevicesThatLeftTheOrderedStatus() {
		when(searchUseCase.isNoLongerOrdered(1, 2)).thenReturn(true);

		publisher.on(DeviceStatusChanged.builder().actor(Actor.of("tester")).deviceId(7).oldStatusId(1).newStatusId(2).build());

		verify(template).convertAndSend("/topic/devices/ordered!", (Object) 7);
	}

	@Test
	void staysSilentWhenTheDeviceWasNotOrdered() {
		when(searchUseCase.isNoLongerOrdered(2, 3)).thenReturn(false);

		publisher.on(DeviceStatusChanged.builder().actor(Actor.of("tester")).deviceId(7).oldStatusId(2).newStatusId(3).build());

		verifyNoInteractions(template);
	}
}