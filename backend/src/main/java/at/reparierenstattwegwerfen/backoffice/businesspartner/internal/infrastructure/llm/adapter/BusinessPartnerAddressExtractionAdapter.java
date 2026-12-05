package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.adapter;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.extraction.BusinessPartnerAddressExtractionService;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.extraction.BusinessPartnerAddressFromShippingLabel;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.mapper.BusinessPartnerAddressExtractionMapper;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.service.BusinessPartnerAddressExtractionPrompt;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 05.12.2026
 */
@Component
@RequiredArgsConstructor
public class BusinessPartnerAddressExtractionAdapter implements BusinessPartnerAddressExtractionService {

	private final BusinessPartnerAddressExtractionPrompt prompt;
	private final BusinessPartnerAddressExtractionMapper mapper;

	@Override
	public BusinessPartnerAddressFromShippingLabel extractAddress(Resource shippingLabel) {
		return mapper.toDomain(prompt.extractAddress(shippingLabel));
	}
}