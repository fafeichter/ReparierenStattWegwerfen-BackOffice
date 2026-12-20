package at.reparierenstattwegwerfen.backoffice.system.internal.application.asyncevent;

import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent.AsyncEventFailed;
import at.reparierenstattwegwerfen.backoffice.system.internal.testsupport.TestAsyncEvent;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
class AsyncEventFailureServiceTests {

	private static final String EVENT_TYPE = TestAsyncEvent.class.getName();
	private static final Instant PUBLICATION_DATE = Instant.parse("2026-12-20T10:15:30Z");

	private final UUID id = UUID.randomUUID();

	private final ApplicationEventPublisher applicationEventPublisher = mock(ApplicationEventPublisher.class);
	private final AsyncEventFailureService service =
		new AsyncEventFailureService(new DomainEventPublisher(applicationEventPublisher));

	@Test
	void doesNotFailAsyncEventsBelowTheRetryLimit() {
		boolean failed = service.failIfRetryLimitReached(id, EVENT_TYPE, PUBLICATION_DATE, 2);

		assertThat(failed).isFalse();
		verifyNoInteractions(applicationEventPublisher);
	}

	@Test
	void failsAsyncEventsAtTheRetryLimitAndAnnouncesIt() {
		boolean failed = service.failIfRetryLimitReached(id, EVENT_TYPE, PUBLICATION_DATE, 3);

		assertThat(failed).isTrue();
		ArgumentCaptor<Object> published = ArgumentCaptor.forClass(Object.class);
		verify(applicationEventPublisher).publishEvent(published.capture());
		assertThat(published.getValue())
			.isInstanceOfSatisfying(AsyncEventFailed.class, event -> {
				assertThat(event.getId()).isEqualTo(id);
				assertThat(event.getEventType()).isEqualTo(EVENT_TYPE);
				assertThat(event.getPublicationDate()).isEqualTo(PUBLICATION_DATE);
			});
	}

	@Test
	void failsAsyncEventsEvenIfTheAnnouncementFails() {
		doThrow(new IllegalArgumentException("value must not be null"))
			.when(applicationEventPublisher).publishEvent(any(Object.class));

		boolean failed = service.failIfRetryLimitReached(id, EVENT_TYPE, PUBLICATION_DATE, 3);

		assertThat(failed).isTrue();
	}
}