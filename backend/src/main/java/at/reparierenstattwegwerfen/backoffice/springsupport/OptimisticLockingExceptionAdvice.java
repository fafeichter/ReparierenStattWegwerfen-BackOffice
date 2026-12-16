package at.reparierenstattwegwerfen.backoffice.springsupport;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @author Fabian Feichter
 * @since 16.12.2026
 */
@RestControllerAdvice
public class OptimisticLockingExceptionAdvice {

	@ExceptionHandler(OptimisticLockingFailureException.class)
	public ProblemDetail handleOptimisticLockingFailure() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
			"The resource was modified by someone else in the meantime. Reload it and try again.");
	}
}