package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.extraction;

import org.springframework.core.io.Resource;

/**
 * @author Fabian Feichter
 * @since 05.12.2026
 */
public interface BusinessPartnerAddressExtractionService {

	BusinessPartnerAddressFromShippingLabel extractAddress(Resource shippingLabel);
}