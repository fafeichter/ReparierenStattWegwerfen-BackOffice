package at.reparierenstattwegwerfen.backoffice.promptengine.internal;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * @author Fabian Feichter
 * @since 16.12.2026
 */
@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
class SlowPromptWarningAspect {

	private static final Duration THRESHOLD = Duration.ofSeconds(10);

	@Around("execution(public * at.reparierenstattwegwerfen.backoffice.promptengine.internal.PromptEngine.execute(..)) && args(promptType, ..)")
	Object warnOnSlowPrompt(ProceedingJoinPoint joinPoint, Class<?> promptType) throws Throwable {
		long start = System.nanoTime();

		try {
			return joinPoint.proceed();
		} finally {
			Duration elapsed = Duration.ofNanos(System.nanoTime() - start);

			if (elapsed.compareTo(THRESHOLD) > 0) {
				log.warn("Slow prompt: {} took {} ms (threshold {} ms)",
					promptType.getName(), elapsed.toMillis(), THRESHOLD.toMillis());
			}
		}
	}
}