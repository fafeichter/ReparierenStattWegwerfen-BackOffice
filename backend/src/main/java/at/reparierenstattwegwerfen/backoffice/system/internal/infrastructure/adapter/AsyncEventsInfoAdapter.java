package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.adapter;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.info.SystemInfoDetails;
import at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent.AsyncEventRetryLimit;
import at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.event.CompletedEventCleanupJob;
import at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.event.FailedEventRetryJob;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
@Component
@RequiredArgsConstructor
public class AsyncEventsInfoAdapter {

	private static final String COMPLETION_MODE_PROPERTY = "spring.modulith.events.completion-mode";
	private static final String DEFAULT_COMPLETION_MODE = "update";
	private static final String REPUBLISH_ON_RESTART_PROPERTY = "spring.modulith.events.republish-outstanding-events-on-restart";

	private final Environment environment;

	SystemInfoDetails.AsyncEventsInfo getAsyncEventsInfo() {
		SystemInfoDetails.AsyncEventsRetryInfo retryInfo = SystemInfoDetails.AsyncEventsRetryInfo.builder()
			.limit(AsyncEventRetryLimit.MAX_COMPLETION_ATTEMPTS)
			.intervalMinutes(Duration.parse(FailedEventRetryJob.INTERVAL).toMinutes())
			.build();
		SystemInfoDetails.CompletedEventsCleanupInfo completedEventsCleanupInfo =
			SystemInfoDetails.CompletedEventsCleanupInfo.builder()
				.deleteAfterDays(CompletedEventCleanupJob.RETENTION.toDays())
				.schedule(CompletedEventCleanupJob.CRON)
				.build();

		return SystemInfoDetails.AsyncEventsInfo.builder()
			.completionMode(environment.getProperty(COMPLETION_MODE_PROPERTY, DEFAULT_COMPLETION_MODE))
			.republishOutstandingEventsOnRestart(
				environment.getProperty(REPUBLISH_ON_RESTART_PROPERTY, Boolean.class, false))
			.retry(retryInfo)
			.completedEventsCleanup(completedEventsCleanupInfo)
			.build();
	}
}