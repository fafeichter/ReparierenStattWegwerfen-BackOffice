package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.address;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface BusinessPartnerAddressUseCase {

	void extractAddressFromImage(Integer businessPartnerId, byte[] shippingLabelImage);
}