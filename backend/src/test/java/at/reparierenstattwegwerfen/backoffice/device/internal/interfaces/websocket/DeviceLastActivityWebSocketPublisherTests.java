package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.activity.DeviceActivityUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.application.activity.DeviceLastActivitySummary;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityCreated;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceLastActivityResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceActivityRestMapper;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class DeviceLastActivityWebSocketPublisherTests {

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceActivityUseCase activityUseCase = mock(DeviceActivityUseCase.class);
	private final DeviceActivityRestMapper mapper = mock(DeviceActivityRestMapper.class);
	private final DeviceLastActivityWebSocketPublisher publisher =
		new DeviceLastActivityWebSocketPublisher(template, activityUseCase, mapper);

	@Test
	void pushesTheLastActivityToTheLastActivityTopic() {
		DeviceLastActivitySummary summary = mock(DeviceLastActivitySummary.class);
		DeviceLastActivityResponse response = mock(DeviceLastActivityResponse.class);
		when(activityUseCase.getLastActivity(3)).thenReturn(summary);
		when(mapper.toLastActivityResponse(summary)).thenReturn(response);

		publisher.on(DeviceActivityCreated.builder().deviceActivityId(3).build());

		verify(template).convertAndSend("/topic/devices/lastactivity", (Object) response);
	}
}