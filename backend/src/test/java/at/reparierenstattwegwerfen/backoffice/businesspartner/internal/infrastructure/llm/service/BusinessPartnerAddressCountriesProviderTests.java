package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountry;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountryRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.dto.CountryReferenceData;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class BusinessPartnerAddressCountriesProviderTests {

	private final BusinessPartnerAddressCountryRepository countryRepository =
		mock(BusinessPartnerAddressCountryRepository.class);
	private final BusinessPartnerAddressCountriesProvider provider =
		new BusinessPartnerAddressCountriesProvider(countryRepository);

	@Test
	void providesNameAndCodeOfEveryCountry() {
		BusinessPartnerAddressCountry austria = mock(BusinessPartnerAddressCountry.class);
		when(austria.getName()).thenReturn("Austria");
		when(austria.getCode()).thenReturn("AT");
		BusinessPartnerAddressCountry germany = mock(BusinessPartnerAddressCountry.class);
		when(germany.getName()).thenReturn("Germany");
		when(germany.getCode()).thenReturn("DE");
		when(countryRepository.getAll()).thenReturn(List.of(austria, germany));

		List<CountryReferenceData> countries = provider.getCountries();

		assertThat(countries).containsExactly(
			CountryReferenceData.builder().name("Austria").code("AT").build(),
			CountryReferenceData.builder().name("Germany").code("DE").build());
	}

	@Test
	void providesNothingWithoutCountries() {
		when(countryRepository.getAll()).thenReturn(List.of());

		assertThat(provider.getCountries()).isEmpty();
	}
}