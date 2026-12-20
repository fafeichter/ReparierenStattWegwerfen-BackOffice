package at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent;

import at.reparierenstattwegwerfen.backoffice.system.internal.testsupport.TestAsyncEvent;
import at.reparierenstattwegwerfen.backoffice.system.internal.testsupport.TestAsyncEventListener;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
class FailedAsyncEventTests {

	private static final Instant PUBLICATION_DATE = Instant.parse("2026-12-20T10:15:30Z");

	private static FailedAsyncEvent.FailedAsyncEventBuilder complete() {
		return FailedAsyncEvent.builder()
			.id(UUID.randomUUID())
			.listenerId(TestAsyncEventListener.LISTENER_ID)
			.eventType(TestAsyncEvent.class.getName())
			.serializedEvent("{\"value\":7}")
			.publicationDate(PUBLICATION_DATE)
			.status("ABANDONED")
			.completionAttempts(3);
	}

	@Test
	void completionAndLastResubmissionDateAreOptional() {
		FailedAsyncEvent failedAsyncEvent = complete().build();

		assertThat(failedAsyncEvent.getCompletionDate()).isNull();
		assertThat(failedAsyncEvent.getLastResubmissionDate()).isNull();
	}

	@Test
	void requiresAllOtherValues() {
		assertThatNullPointerException().isThrownBy(() -> complete().id(null).build());
		assertThatNullPointerException().isThrownBy(() -> complete().listenerId(null).build());
		assertThatNullPointerException().isThrownBy(() -> complete().eventType(null).build());
		assertThatNullPointerException().isThrownBy(() -> complete().serializedEvent(null).build());
		assertThatNullPointerException().isThrownBy(() -> complete().publicationDate(null).build());
		assertThatNullPointerException().isThrownBy(() -> complete().status(null).build());
	}
}