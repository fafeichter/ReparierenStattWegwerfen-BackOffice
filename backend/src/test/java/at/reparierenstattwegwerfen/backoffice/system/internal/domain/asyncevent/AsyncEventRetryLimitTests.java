package at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
class AsyncEventRetryLimitTests {

	@ParameterizedTest
	@CsvSource({
		"0, false",
		"1, false",
		"2, false",
		"3, true",
		"4, true"
	})
	void isReachedAfterThreeCompletionAttempts(int completionAttempts, boolean reached) {
		assertThat(AsyncEventRetryLimit.isReachedAfter(completionAttempts)).isEqualTo(reached);
	}
}