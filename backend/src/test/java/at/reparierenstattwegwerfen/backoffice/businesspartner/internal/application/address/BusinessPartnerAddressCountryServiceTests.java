package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.address;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountry;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountryRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class BusinessPartnerAddressCountryServiceTests {

	private final BusinessPartnerAddressCountryRepository repository = mock(BusinessPartnerAddressCountryRepository.class);
	private final BusinessPartnerAddressCountryService service = new BusinessPartnerAddressCountryService(repository);

	@Test
	void mapsAllCountriesToDetails() {
		when(repository.getAll()).thenReturn(List.of(
			BusinessPartnerAddressCountry.builder().id(1).name("Austria").code("AT").sortOrder(1).build(),
			BusinessPartnerAddressCountry.builder().id(2).name("Germany").code("DE").sortOrder(2).build()));

		assertThat(service.getAllCountries()).containsExactly(
			BusinessPartnerAddressCountryDetails.builder().id(1).name("Austria").code("AT").build(),
			BusinessPartnerAddressCountryDetails.builder().id(2).name("Germany").code("DE").build());
	}
}