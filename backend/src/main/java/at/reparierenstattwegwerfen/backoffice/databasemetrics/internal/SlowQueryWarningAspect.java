package at.reparierenstattwegwerfen.backoffice.databasemetrics.internal;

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
public class SlowQueryWarningAspect {

	private static final Duration THRESHOLD = Duration.ofSeconds(1);

	@Around("execution(* org.springframework.data.repository.Repository+.*(..))")
	public Object warnOnSlowQuery(ProceedingJoinPoint pjp) throws Throwable {
		long start = System.nanoTime();

		try {
			return pjp.proceed();
		} finally {
			Duration elapsed = Duration.ofNanos(System.nanoTime() - start);

			if (elapsed.compareTo(THRESHOLD) > 0) {
				log.warn("Slow query: {} took {} ms (threshold {} ms)",
					pjp.getSignature().toShortString(), elapsed.toMillis(), THRESHOLD.toMillis());
			}
		}
	}
}