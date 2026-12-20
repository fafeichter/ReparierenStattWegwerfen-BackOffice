package at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.websocket;

import at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent.AsyncEventFailed;
import at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.dtos.FailedAsyncEventResponse;
import at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.mapper.FailedAsyncEventRestMapper;
import at.reparierenstattwegwerfen.backoffice.system.internal.testsupport.TestAsyncEvent;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
class FailedAsyncEventWebSocketPublisherTests {

	private static final Instant PUBLICATION_DATE = Instant.parse("2026-12-20T10:15:30Z");

	private final SimpMessagingTemplate template = mock(SimpMessagingTemplate.class);
	private final FailedAsyncEventWebSocketPublisher publisher =
		new FailedAsyncEventWebSocketPublisher(template, Mappers.getMapper(FailedAsyncEventRestMapper.class));

	@Test
	void pushesFailedAsyncEventsToTheFailedAsyncEventsTopic() {
		UUID id = UUID.randomUUID();

		publisher.on(AsyncEventFailed.builder()
			.id(id)
			.eventType(TestAsyncEvent.class.getName())
			.publicationDate(PUBLICATION_DATE)
			.build());

		verify(template).convertAndSend("/topic/system/events/failed", (Object) FailedAsyncEventResponse.builder()
			.id(id)
			.eventClassType(TestAsyncEvent.class.getName())
			.publicationDate(LocalDateTime.ofInstant(PUBLICATION_DATE, ZoneId.systemDefault()))
			.build());
	}
}