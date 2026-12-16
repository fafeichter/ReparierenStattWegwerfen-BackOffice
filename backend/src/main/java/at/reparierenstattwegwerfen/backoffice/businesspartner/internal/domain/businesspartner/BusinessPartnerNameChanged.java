package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
public class BusinessPartnerNameChanged extends AbstractBusinessPartnerEvent {

	private final String firstName;
	private final String lastName;

	@Builder
	public BusinessPartnerNameChanged(Actor actor, Integer businessPartnerId, String firstName, String lastName) {
		super(actor, businessPartnerId);
		this.firstName = firstName;
		this.lastName = lastName;
	}

	public String getNameFormatted() {
		return String.format("%s %s", DisplayValue.orDash(firstName), DisplayValue.orDash(lastName));
	}
}