package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.event;

import lombok.RequiredArgsConstructor;
import org.springframework.modulith.events.FailedEventPublications;
import org.springframework.modulith.events.ResubmissionOptions;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 10.12.2026
 */
@Component
@RequiredArgsConstructor
public class FailedEventRetryJob {

	public static final String INTERVAL = "PT2M";
	private static final int BATCH_SIZE = 50;

	private final FailedEventPublications failedPublications;

	// 2 minutes after last execution
	@Scheduled(fixedDelayString = INTERVAL)
	void retryFailed() {
		var options = ResubmissionOptions.defaults()
			.withBatchSize(BATCH_SIZE);

		failedPublications.resubmit(options);
	}
}