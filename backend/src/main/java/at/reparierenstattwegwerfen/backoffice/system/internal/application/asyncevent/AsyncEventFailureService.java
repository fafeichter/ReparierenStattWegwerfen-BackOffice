package at.reparierenstattwegwerfen.backoffice.system.internal.application.asyncevent;

import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent.AsyncEventFailed;
import at.reparierenstattwegwerfen.backoffice.system.internal.domain.asyncevent.AsyncEventRetryLimit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

/**
 * @author Fabian Feichter
 * @since 20.12.2026
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AsyncEventFailureService implements AsyncEventFailureUseCase {

	private final DomainEventPublisher eventPublisher;

	@Override
	public boolean failIfRetryLimitReached(UUID id, String eventType, Instant publicationDate, int completionAttempts) {
		if (!AsyncEventRetryLimit.isReachedAfter(completionAttempts)) {
			return false;
		}

		// Published synchronously and outside the event publication registry on purpose: a transactional or module
		// listener would itself be stored as an event publication, which could fail and be abandoned again.
		// A failing notification must never change the decision.
		try {
			eventPublisher.publish(AsyncEventFailed.builder()
				.id(id)
				.eventType(eventType)
				.publicationDate(publicationDate)
				.build());
		} catch (RuntimeException exception) {
			log.warn("Could not notify about failed async event {} ({})", id, eventType, exception);
		}

		return true;
	}
}