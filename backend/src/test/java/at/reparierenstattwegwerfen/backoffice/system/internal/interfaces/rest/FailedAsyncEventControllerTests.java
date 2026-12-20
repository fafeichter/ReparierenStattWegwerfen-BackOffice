package at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.asyncevent.FailedAsyncEventDetails;
import at.reparierenstattwegwerfen.backoffice.system.internal.application.asyncevent.FailedAsyncEventUseCase;
import at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.dtos.FailedAsyncEventResponse;
import at.reparierenstattwegwerfen.backoffice.system.internal.interfaces.mapper.FailedAsyncEventRestMapper;
import at.reparierenstattwegwerfen.backoffice.system.internal.testsupport.TestAsyncEvent;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
class FailedAsyncEventControllerTests {

	private static final Instant PUBLICATION_DATE = Instant.parse("2026-12-20T10:15:30Z");

	private final FailedAsyncEventUseCase useCase = mock(FailedAsyncEventUseCase.class);
	private final FailedAsyncEventController controller =
		new FailedAsyncEventController(useCase, Mappers.getMapper(FailedAsyncEventRestMapper.class));

	@Test
	void returnsAllFailedAsyncEventsUnpaged() {
		UUID id = UUID.randomUUID();
		when(useCase.getFailedAsyncEvents()).thenReturn(List.of(FailedAsyncEventDetails.builder()
			.id(id)
			.eventType(TestAsyncEvent.class.getName())
			.publicationDate(PUBLICATION_DATE)
			.build()));

		assertThat(controller.getFailedAsyncEvents()).containsExactly(FailedAsyncEventResponse.builder()
			.id(id)
			.eventClassType(TestAsyncEvent.class.getName())
			.publicationDate(LocalDateTime.ofInstant(PUBLICATION_DATE, ZoneId.systemDefault()))
			.build());
	}

	@Test
	void noFailedAsyncEvents() {
		when(useCase.getFailedAsyncEvents()).thenReturn(List.of());

		assertThat(controller.getFailedAsyncEvents()).isEmpty();
	}
}