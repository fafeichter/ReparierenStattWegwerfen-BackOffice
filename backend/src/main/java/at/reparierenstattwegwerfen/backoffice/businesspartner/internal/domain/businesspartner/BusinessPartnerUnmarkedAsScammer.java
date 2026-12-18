package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
public class BusinessPartnerUnmarkedAsScammer extends AbstractBusinessPartnerEvent {

	@Builder
	public BusinessPartnerUnmarkedAsScammer(Actor actor, Integer businessPartnerId) {
		super(actor, businessPartnerId);
	}
}