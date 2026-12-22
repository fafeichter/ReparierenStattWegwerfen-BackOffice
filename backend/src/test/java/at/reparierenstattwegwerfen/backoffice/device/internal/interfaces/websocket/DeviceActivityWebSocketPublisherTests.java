package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.activity.DeviceActivitySummary;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.activity.DeviceActivityUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityCreated;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceActivityResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceActivityRestMapper;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class DeviceActivityWebSocketPublisherTests {

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceActivityUseCase activityUseCase = mock(DeviceActivityUseCase.class);
	private final DeviceActivityRestMapper mapper = mock(DeviceActivityRestMapper.class);
	private final DeviceActivityWebSocketPublisher publisher =
		new DeviceActivityWebSocketPublisher(template, activityUseCase, mapper);

	@Test
	void pushesTheCreatedActivityToTheActivitiesTopicOfItsDevice() {
		DeviceActivitySummary summary = DeviceActivitySummary.builder().deviceActivityId(3).deviceId(7).build();
		DeviceActivityResponse response = mock(DeviceActivityResponse.class);
		when(activityUseCase.getActivity(3)).thenReturn(summary);
		when(mapper.toResponse(summary)).thenReturn(response);

		publisher.on(DeviceActivityCreated.builder().deviceActivityId(3).build());

		verify(template).convertAndSend("/topic/devices/7/activities", (Object) response);
	}
}