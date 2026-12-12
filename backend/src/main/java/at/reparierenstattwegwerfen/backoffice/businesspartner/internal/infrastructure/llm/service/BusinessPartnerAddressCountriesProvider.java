package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountryRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.model.CountryReferenceData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 29.11.2026
 */
@Component
@RequiredArgsConstructor
public class BusinessPartnerAddressCountriesProvider {

	private final BusinessPartnerAddressCountryRepository countryRepository;

	@Transactional(readOnly = true)
	public List<CountryReferenceData> getCountries() {
		return countryRepository.getAllBusinessPartnerAddressCountries()
			.stream()
			.map(country -> CountryReferenceData.builder()
				.name(country.getName())
				.code(country.getCode())
				.build())
			.toList();
	}
}