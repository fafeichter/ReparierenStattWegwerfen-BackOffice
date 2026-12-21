package at.reparierenstattwegwerfen.backoffice.promptengine.internal;

import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class PromptEngineAspectsTests {

	private final ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);

	@Test
	void slowPromptWarningReturnsTheResultOfAFastPrompt() throws Throwable {
		when(joinPoint.proceed()).thenReturn("result");

		Object result = new SlowPromptWarningAspect().warnOnSlowPrompt(joinPoint, String.class);

		assertThat(result).isEqualTo("result");
	}

	@Test
	void slowPromptWarningRethrowsFailures() throws Throwable {
		IllegalStateException failure = new IllegalStateException("llm down");
		when(joinPoint.proceed()).thenThrow(failure);
		SlowPromptWarningAspect aspect = new SlowPromptWarningAspect();

		assertThatThrownBy(() -> aspect.warnOnSlowPrompt(joinPoint, String.class)).isSameAs(failure);
	}

	@Test
	void executionTimeLoggerReturnsTheResult() throws Throwable {
		when(joinPoint.proceed()).thenReturn("result");

		Object result = new PromptEngineExecutionTimeLogger().logExecutionTime(joinPoint, String.class);

		assertThat(result).isEqualTo("result");
		verify(joinPoint).proceed();
	}

	@Test
	void executionTimeLoggerRethrowsFailures() throws Throwable {
		IllegalStateException failure = new IllegalStateException("llm down");
		when(joinPoint.proceed()).thenThrow(failure);
		PromptEngineExecutionTimeLogger logger = new PromptEngineExecutionTimeLogger();

		assertThatThrownBy(() -> logger.logExecutionTime(joinPoint, String.class)).isSameAs(failure);
	}
}