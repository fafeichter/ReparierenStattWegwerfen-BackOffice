package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address;

/**
 * @author Fabian Feichter
 * @since 13.10.2026
 */
public interface BusinessPartnerAddressRepository {
	BusinessPartnerAddress getBusinessPartnerAddressById(Integer businessPartnerAddressId);

	BusinessPartnerAddress saveBusinessPartnerAddress(BusinessPartnerAddress address);
}