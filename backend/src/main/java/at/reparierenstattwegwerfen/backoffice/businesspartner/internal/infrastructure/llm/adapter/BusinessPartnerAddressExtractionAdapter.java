package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.adapter;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressExtractionPort;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressFromShippingLabel;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.mapper.BusinessPartnerAddressExtractionMapper;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.service.BusinessPartnerAddressExtractionPrompt;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 05.12.2026
 */
@Component
@RequiredArgsConstructor
public class BusinessPartnerAddressExtractionAdapter implements BusinessPartnerAddressExtractionPort {

	private final BusinessPartnerAddressExtractionPrompt prompt;
	private final BusinessPartnerAddressExtractionMapper mapper;

	@Override
	public BusinessPartnerAddressFromShippingLabel extractAddress(byte[] shippingLabelImage) {
		return mapper.toDomain(prompt.extractAddress(new ByteArrayResource(shippingLabelImage)));
	}
}