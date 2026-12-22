package at.reparierenstattwegwerfen.backoffice.databasemetrics.internal;

import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class SlowQueryWarningAspectTests {

	private final ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
	private final SlowQueryWarningAspect aspect = new SlowQueryWarningAspect();

	@Test
	void returnsTheResultOfTheFastQuery() throws Throwable {
		when(joinPoint.proceed()).thenReturn("result");

		assertThat(aspect.warnOnSlowQuery(joinPoint)).isEqualTo("result");
	}

	@Test
	void passesExceptionsOfTheQueryOn() throws Throwable {
		IllegalStateException failure = new IllegalStateException("db down");
		when(joinPoint.proceed()).thenThrow(failure);

		assertThatThrownBy(() -> aspect.warnOnSlowQuery(joinPoint)).isSameAs(failure);
	}
}