package at.reparierenstattwegwerfen.backoffice.springsupport.internal;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainValidationException;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.orm.ObjectRetrievalFailureException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
@RestControllerAdvice
public class RestExceptionAdvice extends ResponseEntityExceptionHandler {

	@ExceptionHandler(DomainValidationException.class)
	public ProblemDetail handleDomainValidation(DomainValidationException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
	}

	@ExceptionHandler({EntityNotFoundException.class, ObjectRetrievalFailureException.class})
	public ProblemDetail handleNotFound(RuntimeException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
	}

	@ExceptionHandler(OptimisticLockingFailureException.class)
	public ProblemDetail handleOptimisticLockingFailure() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
			"The resource was modified by someone else in the meantime. Reload it and try again.");
	}
}