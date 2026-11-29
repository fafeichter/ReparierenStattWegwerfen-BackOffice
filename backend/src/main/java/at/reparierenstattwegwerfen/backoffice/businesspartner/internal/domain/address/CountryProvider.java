package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 29.11.2026
 */
@Component
@RequiredArgsConstructor
public class CountryProvider {

	private final BusinessPartnerAddressCountryRepository countryRepository;

	public List<Country> getCountries() {
		return countryRepository.findAll()
			.stream()
			.map(country -> Country.builder()
				.name(country.getName())
				.code(country.getCode())
				.build())
			.toList();
	}
}