package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in;

import org.springframework.core.io.Resource;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface BusinessPartnerAddressUseCase {

	void extractAddressFromImage(Integer businessPartnerId, Resource shippingLabelImage);
}