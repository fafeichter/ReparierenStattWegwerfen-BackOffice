package at.reparierenstattwegwerfen.backoffice.system.internal.infrastructure.event;

import at.reparierenstattwegwerfen.backoffice.system.internal.application.asyncevent.AsyncEventFailureUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.modulith.events.AbandonPolicy;
import org.springframework.modulith.events.EventPublication;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
@Component
@RequiredArgsConstructor
public class RetryLimitAbandonPolicy implements AbandonPolicy {

	private final AsyncEventFailureUseCase asyncEventFailureUseCase;

	@Override
	public Decision shouldAbandon(EventPublication publication) {
		boolean failed = asyncEventFailureUseCase.failIfRetryLimitReached(
			publication.getIdentifier(),
			publication.getEvent().getClass().getName(),
			publication.getPublicationDate(),
			publication.getCompletionAttempts());

		return failed ? Decision.ABANDON : Decision.DEFAULT;
	}
}