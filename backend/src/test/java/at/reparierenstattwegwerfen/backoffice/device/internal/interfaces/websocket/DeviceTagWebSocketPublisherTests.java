package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.tags.DeviceTagsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagAdded;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagRemoved;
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
class DeviceTagWebSocketPublisherTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceTagsUseCase tagsUseCase = mock(DeviceTagsUseCase.class);
	private final NamedIdRestMapper mapper = mock(NamedIdRestMapper.class);
	private final DeviceTagWebSocketPublisher publisher =
		new DeviceTagWebSocketPublisher(template, tagsUseCase, mapper);

	@Test
	void pushesTheAddedTagToTheTagsTopicOfTheDevice() {
		NamedIdRef tag = new NamedIdRef(3, "Fragile");
		NamedIdResponse response = NamedIdResponse.builder().id(3).name("Fragile").build();
		when(tagsUseCase.getTag(3)).thenReturn(tag);
		when(mapper.toResponse(tag)).thenReturn(response);

		publisher.on(DeviceTagAdded.builder().actor(ACTOR).deviceId(7).newDeviceTagId(3).build());

		verify(template).convertAndSend("/topic/devices/7/tags", response);
	}

	@Test
	void announcesTheIdOfTheRemovedTag() {
		publisher.on(DeviceTagRemoved.builder().actor(ACTOR).deviceId(7).oldDeviceTagId(3).build());

		verify(template).convertAndSend("/topic/devices/7/tags!", 3);
		verifyNoInteractions(tagsUseCase);
	}
}