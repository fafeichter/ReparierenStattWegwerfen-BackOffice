package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.search.DeviceSearchUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.search.DeviceToFinishSummary;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceToFinishResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceSearchRestMapper;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class DeviceToFinishWebSocketPublisherTests {

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceSearchUseCase searchUseCase = mock(DeviceSearchUseCase.class);
	private final DeviceSearchRestMapper mapper = mock(DeviceSearchRestMapper.class);
	private final DeviceToFinishWebSocketPublisher publisher =
		new DeviceToFinishWebSocketPublisher(template, searchUseCase, mapper);

	@Test
	void pushesTheDeviceToTheToFinishTopic() {
		DeviceToFinishSummary summary = mock(DeviceToFinishSummary.class);
		DeviceToFinishResponse response = mock(DeviceToFinishResponse.class);
		when(searchUseCase.getDeviceToFinish(7)).thenReturn(summary);
		when(mapper.toToFinishResponse(summary)).thenReturn(response);

		publisher.on(DeviceStatusChanged.builder().actor(Actor.of("tester")).deviceId(7).oldStatusId(1).newStatusId(2).build());

		verify(template).convertAndSend("/topic/devices/to-finish", (Object) response);
	}

	@Test
	void announcesDevicesThatAreNotToFinishAnymore() {
		when(searchUseCase.isNoLongerToFinish(2, 3)).thenReturn(true);

		publisher.sendDeviceNotToFinishAnymoreUpdate(
			DeviceStatusChanged.builder().actor(Actor.of("tester")).deviceId(7).oldStatusId(2).newStatusId(3).build());

		verify(template).convertAndSend("/topic/devices/to-finish!", (Object) 7);
	}

	@Test
	void staysSilentWhenTheDeviceIsStillToFinish() {
		when(searchUseCase.isNoLongerToFinish(2, 4)).thenReturn(false);

		publisher.sendDeviceNotToFinishAnymoreUpdate(
			DeviceStatusChanged.builder().actor(Actor.of("tester")).deviceId(7).oldStatusId(2).newStatusId(4).build());

		verifyNoInteractions(template);
	}
}