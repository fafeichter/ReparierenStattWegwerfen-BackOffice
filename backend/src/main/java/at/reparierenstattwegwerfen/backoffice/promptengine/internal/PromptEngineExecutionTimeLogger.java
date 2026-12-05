package at.reparierenstattwegwerfen.backoffice.promptengine.internal;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

/**
 * @author Fabian Feichter
 * @since 05.12.2026
 */
@Slf4j
@Aspect
@Component
class PromptEngineExecutionTimeLogger {

	@Around("execution(public * at.reparierenstattwegwerfen.backoffice.promptengine.internal.PromptEngine.execute(..)) && args(promptType, ..)")
	Object logExecutionTime(ProceedingJoinPoint joinPoint, Class<?> promptType) throws Throwable {
		StopWatch stopWatch = new StopWatch();
		stopWatch.start();

		Object result = joinPoint.proceed();

		stopWatch.stop();

		log.debug("Prompt {} executed in {} ms", promptType.getName(), stopWatch.getTotalTimeMillis());

		return result;
	}
}