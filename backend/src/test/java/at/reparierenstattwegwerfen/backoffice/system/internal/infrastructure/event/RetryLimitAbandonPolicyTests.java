package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.event;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.asyncevent.AsyncEventFailureUseCase;
import at.reparierenstattwegwerfen.backoffice.system.internal.testsupport.TestAsyncEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.events.AbandonPolicy.Decision;
import org.springframework.modulith.events.EventPublication;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
class RetryLimitAbandonPolicyTests {

	private static final Instant PUBLICATION_DATE = Instant.parse("2026-12-20T10:15:30Z");

	private final UUID id = UUID.randomUUID();

	private final AsyncEventFailureUseCase useCase = mock(AsyncEventFailureUseCase.class);
	private final EventPublication publication = mock(EventPublication.class);
	private final RetryLimitAbandonPolicy policy = new RetryLimitAbandonPolicy(useCase);

	@BeforeEach
	void setUp() {
		when(publication.getIdentifier()).thenReturn(id);
		when(publication.getEvent()).thenReturn(new TestAsyncEvent(7));
		when(publication.getPublicationDate()).thenReturn(PUBLICATION_DATE);
		when(publication.getCompletionAttempts()).thenReturn(3);
	}

	@Test
	void handsThePublicationToTheUseCase() {
		policy.shouldAbandon(publication);

		verify(useCase).failIfRetryLimitReached(id, TestAsyncEvent.class.getName(), PUBLICATION_DATE, 3);
	}

	@Test
	void abandonsWhenTheAsyncEventFailed() {
		when(useCase.failIfRetryLimitReached(any(), anyString(), any(), anyInt())).thenReturn(true);

		assertThat(policy.shouldAbandon(publication)).isEqualTo(Decision.ABANDON);
	}

	@Test
	void leavesTheDecisionToSpringModulithOtherwise() {
		when(useCase.failIfRetryLimitReached(any(), anyString(), any(), anyInt())).thenReturn(false);

		assertThat(policy.shouldAbandon(publication)).isEqualTo(Decision.DEFAULT);
	}
}