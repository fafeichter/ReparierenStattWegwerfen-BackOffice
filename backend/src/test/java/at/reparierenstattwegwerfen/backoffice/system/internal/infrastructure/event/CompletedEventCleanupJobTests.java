package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.event;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.events.CompletedEventPublications;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class CompletedEventCleanupJobTests {

	private final CompletedEventPublications completedPublications = mock(CompletedEventPublications.class);
	private final CompletedEventCleanupJob job = new CompletedEventCleanupJob(completedPublications);

	@Test
	void deletesCompletedEventsOlderThanTheRetention() {
		job.deleteOldCompleted();

		verify(completedPublications).deletePublicationsOlderThan(CompletedEventCleanupJob.RETENTION);
	}
}