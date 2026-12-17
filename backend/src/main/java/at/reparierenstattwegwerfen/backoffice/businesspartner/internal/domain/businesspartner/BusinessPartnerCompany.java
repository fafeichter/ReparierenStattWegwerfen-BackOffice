package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
public final class BusinessPartnerCompany extends BusinessPartner {

	private final String name;
	private final String uid;

	@Builder(builderMethodName = "reconstitute")
	private BusinessPartnerCompany(Integer id, String name, String uid, String firstName, String lastName,
								   PhoneNumber telephone, EmailAddress email, boolean scammer, BusinessPartnerAddress address) {
		super(id, firstName, lastName, telephone, email, scammer, address);
		this.name = name;
		this.uid = uid;
	}

	public static BusinessPartnerCompany create(String name, String uid, String contactFirstName,
												String contactLastName, BusinessPartnerAddress address, Actor actor) {
		BusinessPartnerCompany company = new BusinessPartnerCompany(null, name, uid, contactFirstName, contactLastName,
			null, null, false, address);
		company.recordCreation(actor);
		return company;
	}
}