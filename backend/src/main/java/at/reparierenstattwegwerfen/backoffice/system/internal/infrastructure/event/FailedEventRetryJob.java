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

	public static final String INTERVAL = "PT5M";
	private static final int BATCH_SIZE = 50;
	private static final Duration MIN_AGE = Duration.ofSeconds(30);

	private final FailedEventPublications failedPublications;

	// 5 minutes after last execution
	@Scheduled(fixedDelayString = INTERVAL)
	void retryFailed() {
		var options = ResubmissionOptions.defaults()
			.withBatchSize(BATCH_SIZE) // max publications per run
			.withMinAge(MIN_AGE); // skip very recent failures

		failedPublications.resubmit(options);
	}
}