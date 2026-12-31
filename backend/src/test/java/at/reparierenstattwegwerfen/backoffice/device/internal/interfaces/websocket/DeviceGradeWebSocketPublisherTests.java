package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.grade.DeviceGradeUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeChanged;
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
class DeviceGradeWebSocketPublisherTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final DeviceGradeUseCase gradeUseCase = mock(DeviceGradeUseCase.class);
	private final NamedIdRestMapper mapper = mock(NamedIdRestMapper.class);
	private final DeviceGradeWebSocketPublisher publisher =
		new DeviceGradeWebSocketPublisher(template, gradeUseCase, mapper);

	@Test
	void pushesTheChangedGradeToItsTopicOfTheDevice() {
		NamedIdRef grade = new NamedIdRef(3, "A - Like new");
		NamedIdResponse response = NamedIdResponse.builder().id(3).name("A - Like new").build();
		when(gradeUseCase.getGrade(7)).thenReturn(grade);
		when(mapper.toResponse(grade)).thenReturn(response);

		publisher.on(DeviceGradeChanged.builder().actor(ACTOR).deviceId(7).newGradeId(1).build());

		verify(template).convertAndSend("/topic/devices/7/grade", (Object) response);
	}
}