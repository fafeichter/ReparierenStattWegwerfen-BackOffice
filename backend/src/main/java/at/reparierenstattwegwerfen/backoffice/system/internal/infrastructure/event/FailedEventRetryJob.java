package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.event;

import lombok.RequiredArgsConstructor;
import org.springframework.modulith.events.FailedEventPublications;
import org.springframework.modulith.events.ResubmissionOptions;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * @author Fabian Feichter
 * @since 10.12.2026
 */
@Component
@RequiredArgsConstructor
public class FailedEventRetryJob {

	private static final int MAX_ATTEMPTS = 5;

	private final FailedEventPublications failedPublications;

	// 5 minutes after last execution
	@Scheduled(fixedDelayString = "PT5M")
	void retryFailed() {
		var options = ResubmissionOptions.defaults()
			.withBatchSize(50) // max publications per run
			.withMinAge(Duration.ofSeconds(30)) // skip very recent failures
			.withFilter(publication -> // stop after N attempts
				publication.getCompletionAttempts() < MAX_ATTEMPTS);

		failedPublications.resubmit(options);
	}
}