package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public final class BusinessPartnerPerson extends BusinessPartner {

	@Builder(builderMethodName = "reconstitute")
	private BusinessPartnerPerson(Integer id, String firstName, String lastName, PhoneNumber telephone, EmailAddress email,
								  boolean scammer, BusinessPartnerAddress address) {
		super(id, firstName, lastName, telephone, email, scammer, address);
	}

	public static BusinessPartnerPerson create(String firstName, String lastName, BusinessPartnerAddress address,
											   Actor actor) {
		BusinessPartnerPerson person = new BusinessPartnerPerson(null, firstName, lastName, null, null, false, address);
		person.recordCreation(actor);
		return person;
	}

	public static BusinessPartnerPerson createPlaceholder(String firstName, String lastName, Actor actor) {
		return create(firstName, lastName, null, actor);
	}

	@Override
	public String getName() {
		return getFirstName() + " " + getLastName();
	}
}