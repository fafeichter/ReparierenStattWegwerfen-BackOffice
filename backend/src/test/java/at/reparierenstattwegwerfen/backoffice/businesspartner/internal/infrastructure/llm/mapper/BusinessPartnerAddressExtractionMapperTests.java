package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.mapper;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountry;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountryRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressFromShippingLabel;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.dto.BusinessPartnerAddressLlmResponse;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class BusinessPartnerAddressExtractionMapperTests {

	private final BusinessPartnerAddressCountryRepository countryRepository =
		mock(BusinessPartnerAddressCountryRepository.class);
	private final BusinessPartnerAddressExtractionMapper mapper = new BusinessPartnerAddressExtractionMapperImpl(
		new BusinessPartnerAddressCountryReferenceResolver(countryRepository));

	@Test
	void resolvesTheCountryByItsCodeAndKeepsTheAddressParts() {
		BusinessPartnerAddressCountry austria = BusinessPartnerAddressCountry.builder()
			.id(1)
			.name("Austria")
			.code("AT")
			.build();
		when(countryRepository.getByCode("AT")).thenReturn(austria);

		BusinessPartnerAddressFromShippingLabel label = mapper.toDomain(new BusinessPartnerAddressLlmResponse(
			"Max", "Mustermann", "Hauptstrasse", "1", "1010", "Wien", "AT"));

		assertThat(label.getFirstName()).isEqualTo("Max");
		assertThat(label.getLastName()).isEqualTo("Mustermann");
		assertThat(label.getStreet()).isEqualTo("Hauptstrasse");
		assertThat(label.getHouseNumber()).isEqualTo("1");
		assertThat(label.getZipCode()).isEqualTo("1010");
		assertThat(label.getCity()).isEqualTo("Wien");
		assertThat(label.getCountry()).isSameAs(austria);
	}

	@Test
	void missingResponseIsMappedToNull() {
		assertThat(mapper.toDomain(null)).isNull();
	}
}