package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain;

import lombok.Getter;
import lombok.Setter;

/**
 * @author Fabian Feichter
 * @since 28.11.2026
 */
@Getter
@Setter
public final class BusinessPartnerCompany extends BusinessPartner {
	private String name;
	private String uid;

	@Override
	public String getName() {
		return name;
	}
}