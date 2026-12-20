package at.reparierenstattwegwerfen.backoffice.system.internal.application.asyncevent;

import at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent.FailedAsyncEvent;
import at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent.FailedAsyncEventRepository;
import at.reparierenstattwegwerfen.backoffice.system.internal.testsupport.OtherTestAsyncEvent;
import at.reparierenstattwegwerfen.backoffice.system.internal.testsupport.TestAsyncEvent;
import at.reparierenstattwegwerfen.backoffice.system.internal.testsupport.TestAsyncEventListener;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
class FailedAsyncEventServiceTests {

	private static final Instant NEWER_PUBLICATION_DATE = Instant.parse("2026-12-20T10:00:00Z");
	private static final Instant OLDER_PUBLICATION_DATE = Instant.parse("2026-12-19T10:00:00Z");

	private final FailedAsyncEventRepository repository = mock(FailedAsyncEventRepository.class);
	private final FailedAsyncEventService service =
		new FailedAsyncEventService(repository, Mappers.getMapper(FailedAsyncEventDetailsMapper.class));

	private static FailedAsyncEvent failedAsyncEvent(Class<?> eventType, Instant publicationDate) {
		return FailedAsyncEvent.builder()
			.id(UUID.randomUUID())
			.listenerId(TestAsyncEventListener.LISTENER_ID)
			.eventType(eventType.getName())
			.serializedEvent("{}")
			.publicationDate(publicationDate)
			.status("ABANDONED")
			.completionAttempts(3)
			.build();
	}

	@Test
	void returnsOnlyWhatTheFrontendNeedsInTheRepositorysOrder() {
		FailedAsyncEvent first = failedAsyncEvent(TestAsyncEvent.class, NEWER_PUBLICATION_DATE);
		FailedAsyncEvent second = failedAsyncEvent(OtherTestAsyncEvent.class, OLDER_PUBLICATION_DATE);
		when(repository.findAll()).thenReturn(List.of(first, second));

		assertThat(service.getFailedAsyncEvents()).containsExactly(
			FailedAsyncEventDetails.builder()
				.id(first.getId())
				.eventType(TestAsyncEvent.class.getName())
				.publicationDate(NEWER_PUBLICATION_DATE)
				.build(),
			FailedAsyncEventDetails.builder()
				.id(second.getId())
				.eventType(OtherTestAsyncEvent.class.getName())
				.publicationDate(OLDER_PUBLICATION_DATE)
				.build());
	}

	@Test
	void noFailedAsyncEvents() {
		when(repository.findAll()).thenReturn(List.of());

		assertThat(service.getFailedAsyncEvents()).isEmpty();
	}
}