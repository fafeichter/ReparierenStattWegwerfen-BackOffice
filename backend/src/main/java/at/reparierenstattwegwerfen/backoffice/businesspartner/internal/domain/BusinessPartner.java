package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddress;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Fabian Feichter
 * @since 13.10.2026
 */
@Getter
@Setter
public abstract sealed class BusinessPartner implements NamedId permits BusinessPartnerPerson, BusinessPartnerCompany {
	private Integer id;
	private String firstName;
	private String lastName;
	private String telephone;
	private String email;
	private Boolean scammer;
	private BusinessPartnerAddress address;

	@Override
	public abstract String getName();
}