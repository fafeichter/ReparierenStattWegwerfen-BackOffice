package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.mapper;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountry;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountryRepository;
import lombok.RequiredArgsConstructor;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Fabian Feichter
 * @since 05.12.2026
 */
@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BusinessPartnerAddressCountryReferenceResolver {

	private final BusinessPartnerAddressCountryRepository businessPartnerAddressCountryRepository;

	@Named("country")
	public BusinessPartnerAddressCountry model(String countryCode) {
		return businessPartnerAddressCountryRepository.getBusinessPartnerAddressCountryByCode(countryCode);
	}
}