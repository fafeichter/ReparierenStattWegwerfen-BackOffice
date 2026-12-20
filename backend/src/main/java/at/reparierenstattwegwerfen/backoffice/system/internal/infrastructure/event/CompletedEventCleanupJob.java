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

	public static final Duration RETENTION = Duration.ofDays(30);
	public static final String CRON = "0 0 3 * * ?";

	private final CompletedEventPublications completedPublications;

	// daily at 3:00 AM
	@Scheduled(cron = CRON)
	void deleteOldCompleted() {
		completedPublications.deletePublicationsOlderThan(RETENTION);
	}
}