package at.reparierenstattwegwerfen.backoffice.device.internal.application;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.AggregateRoot;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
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