package at.reparierenstattwegwerfen.backoffice.springsupport;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.AggregateRoot;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 16.12.2026
 */
@Component
@RequiredArgsConstructor
public class DomainEventPublisher {

	private final ApplicationEventPublisher events;

	public void publishEventsOf(AggregateRoot aggregate) {
		aggregate.pullDomainEvents().forEach(events::publishEvent);
	}

	public void publishEventsOf(AggregateRoot aggregate, Integer persistedId) {
		aggregate.pullDomainEvents(persistedId).forEach(events::publishEvent);
	}

	public void publish(DomainEvent event) {
		events.publishEvent(event);
	}
}