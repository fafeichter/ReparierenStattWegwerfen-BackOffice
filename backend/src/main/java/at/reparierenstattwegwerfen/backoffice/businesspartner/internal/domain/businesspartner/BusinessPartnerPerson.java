package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import lombok.Builder;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public final class BusinessPartnerPerson extends BusinessPartner {

	@Builder(builderMethodName = "reconstitute")
	private BusinessPartnerPerson(Integer id, String firstName, String lastName, String telephone, String email,
								  Boolean scammer, BusinessPartnerAddress address) {
		super(id, firstName, lastName, telephone, email, scammer, address);
	}

	public static BusinessPartnerPerson create(String firstName, String lastName, BusinessPartnerAddress address) {
		return new BusinessPartnerPerson(null, firstName, lastName, null, null, null, address);
	}

	public static BusinessPartnerPerson createPlaceholder(String firstName, String lastName) {
		return create(firstName, lastName, null);
	}

	@Override
	public String getName() {
		return getFirstName() + " " + getLastName();
	}
}