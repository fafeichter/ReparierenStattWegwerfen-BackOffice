package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.adapter;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.info.SystemInfoDetails;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
class SystemInfoAdapterTests {

	private final MockEnvironment environment = new MockEnvironment();
	private final SystemInfoAdapter adapter = new SystemInfoAdapter(environment, null, null, null, null, null, null);

	@Test
	void asyncEventsInfoContainsTheConfiguration() {
		environment.setProperty("spring.modulith.events.completion-mode", "delete");
		environment.setProperty("spring.modulith.events.republish-outstanding-events-on-restart", "true");

		assertThat(adapter.getAsyncEventsInfo()).isEqualTo(SystemInfoDetails.AsyncEventsInfo.builder()
			.completionMode("delete")
			.republishOutstandingEventsOnRestart(true)
			.retry(SystemInfoDetails.AsyncEventsRetryInfo.builder()
				.limit(3)
				.intervalMinutes(5L)
				.build())
			.completedEventsCleanup(SystemInfoDetails.CompletedEventsCleanupInfo.builder()
				.deleteAfterDays(30L)
				.schedule("0 0 3 * * ?")
				.build())
			.build());
	}

	@Test
	void asyncEventsInfoFallsBackToSpringModulithDefaults() {
		SystemInfoDetails.AsyncEventsInfo asyncEventsInfo = adapter.getAsyncEventsInfo();

		assertThat(asyncEventsInfo.getCompletionMode()).isEqualTo("update");
		assertThat(asyncEventsInfo.getRepublishOutstandingEventsOnRestart()).isFalse();
	}
}