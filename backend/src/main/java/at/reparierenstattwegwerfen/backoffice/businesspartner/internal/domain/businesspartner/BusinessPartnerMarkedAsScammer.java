package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
public class BusinessPartnerMarkedAsScammer extends AbstractBusinessPartnerEvent {

	@Builder
	public BusinessPartnerMarkedAsScammer(Actor actor, Integer businessPartnerId) {
		super(actor, businessPartnerId);
	}
}