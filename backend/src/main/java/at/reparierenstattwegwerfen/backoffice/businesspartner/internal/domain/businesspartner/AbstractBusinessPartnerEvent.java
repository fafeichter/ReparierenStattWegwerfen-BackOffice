package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainEvent;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
public abstract class AbstractBusinessPartnerEvent extends DomainEvent {

	private final Actor actor;
	private final Integer businessPartnerId;

	protected AbstractBusinessPartnerEvent(Actor actor, Integer businessPartnerId) {
		this.actor = actor;
		this.businessPartnerId = businessPartnerId;
	}
}