package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
public class BusinessPartnerAddressChanged extends AbstractBusinessPartnerEvent {

	private final Integer businessPartnerAddressId;

	@Builder
	public BusinessPartnerAddressChanged(Actor actor, Integer businessPartnerId, Integer businessPartnerAddressId) {
		super(actor, businessPartnerId);
		this.businessPartnerAddressId = businessPartnerAddressId;
	}
}