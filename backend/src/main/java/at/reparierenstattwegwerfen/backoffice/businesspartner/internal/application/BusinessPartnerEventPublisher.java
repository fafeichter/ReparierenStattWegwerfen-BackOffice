package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartner;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Component
@RequiredArgsConstructor
public class BusinessPartnerEventPublisher {

	private final ApplicationEventPublisher events;

	public void publishPendingEvents(BusinessPartner businessPartner) {
		businessPartner.pullDomainEvents().forEach(events::publishEvent);
	}
}