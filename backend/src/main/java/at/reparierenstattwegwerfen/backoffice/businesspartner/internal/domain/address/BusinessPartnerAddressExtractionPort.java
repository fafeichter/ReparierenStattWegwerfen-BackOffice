package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface BusinessPartnerAddressExtractionPort {

	BusinessPartnerAddressFromShippingLabel extractAddress(byte[] shippingLabelImage);
}