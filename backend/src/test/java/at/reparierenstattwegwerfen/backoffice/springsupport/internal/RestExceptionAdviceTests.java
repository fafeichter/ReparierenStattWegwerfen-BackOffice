package at.reparierenstattwegwerfen.backoffice.springsupport.internal;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainValidationException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class RestExceptionAdviceTests {

	private final RestExceptionAdvice advice = new RestExceptionAdvice();

	@Test
	void domainValidationBecomesBadRequest() {
		ProblemDetail problem = advice.handleDomainValidation(new DomainValidationException("Price must not be negative"));

		assertThat(problem.getStatus()).isEqualTo(400);
		assertThat(problem.getDetail()).isEqualTo("Price must not be negative");
	}

	@Test
	void missingEntityBecomesNotFound() {
		ProblemDetail problem = advice.handleNotFound(new EntityNotFoundException("BusinessPartner 5 not found"));

		assertThat(problem.getStatus()).isEqualTo(404);
		assertThat(problem.getDetail()).isEqualTo("BusinessPartner 5 not found");
	}

	@Test
	void optimisticLockingFailureBecomesConflict() {
		ProblemDetail problem = advice.handleOptimisticLockingFailure();

		assertThat(problem.getStatus()).isEqualTo(409);
	}
}