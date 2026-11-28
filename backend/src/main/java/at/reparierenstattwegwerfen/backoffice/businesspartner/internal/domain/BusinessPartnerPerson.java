package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain;

/**
 * @author Fabian Feichter
 * @since 28.11.2026
 */
public final class BusinessPartnerPerson extends BusinessPartner {

	@Override
	public String getName() {
		return getFirstName() + " " + getLastName();
	}
}