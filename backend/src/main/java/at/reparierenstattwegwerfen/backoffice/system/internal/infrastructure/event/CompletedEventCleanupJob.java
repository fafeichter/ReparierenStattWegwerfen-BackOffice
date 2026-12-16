package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.event;

import lombok.RequiredArgsConstructor;
import org.springframework.modulith.events.CompletedEventPublications;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * @author Fabian Feichter
 * @since 16.12.2026
 */
@Component
@RequiredArgsConstructor
public class CompletedEventCleanupJob {

	private static final Duration RETENTION = Duration.ofDays(30);

	private final CompletedEventPublications completedPublications;

	// daily at 3:00 AM
	@Scheduled(cron = "0 0 3 * * ?")
	void deleteOldCompleted() {
		completedPublications.deletePublicationsOlderThan(RETENTION);
	}
}