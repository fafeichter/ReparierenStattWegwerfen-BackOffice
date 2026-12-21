package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountry;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.*;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class BusinessPartnerDetailsMapperTests {

	private final BusinessPartnerDetailsMapper mapper = new BusinessPartnerDetailsMapper();

	private static BusinessPartnerAddress address() {
		return BusinessPartnerAddress.reconstitute()
			.id(8)
			.street("Hauptstrasse")
			.houseNumber("1a")
			.zipCode("1010")
			.city("Wien")
			.country(BusinessPartnerAddressCountry.builder().id(1).name("Austria").code("AT").sortOrder(1).build())
			.build();
	}

	private static BusinessPartnerAddressDetails addressDetails() {
		return BusinessPartnerAddressDetails.builder()
			.id(8)
			.street("Hauptstrasse")
			.houseNumber("1a")
			.zipCode("1010")
			.city("Wien")
			.country("Austria")
			.build();
	}

	private static BusinessPartnerPerson person(BusinessPartnerAddress address) {
		return BusinessPartnerPerson.reconstitute()
			.id(5)
			.firstName("Max")
			.lastName("Mustermann")
			.telephone(PhoneNumber.of("+43 660 1234567"))
			.email(EmailAddress.of("max@example.com"))
			.scammer(true)
			.address(address)
			.build();
	}

	private static BusinessPartnerCompany company(BusinessPartnerAddress address) {
		return BusinessPartnerCompany.reconstitute()
			.id(6)
			.name("Muster GmbH")
			.uid("ATU12345678")
			.firstName("Erika")
			.lastName("Musterfrau")
			.telephone(PhoneNumber.of("+43 1 5551234"))
			.email(EmailAddress.of("office@example.com"))
			.scammer(false)
			.address(address)
			.build();
	}

	@Test
	void mapsAPersonToDetails() {
		assertThat(mapper.toDetails(person(address()))).isEqualTo(BusinessPartnerDetails.Person.builder()
			.id(5)
			.firstName("Max")
			.lastName("Mustermann")
			.telephone("+43 660 1234567")
			.email("max@example.com")
			.scammer(true)
			.address(addressDetails())
			.build());
	}

	@Test
	void mapsACompanyToDetails() {
		assertThat(mapper.toDetails(company(address()))).isEqualTo(BusinessPartnerDetails.Company.builder()
			.id(6)
			.name("Muster GmbH")
			.uid("ATU12345678")
			.firstName("Erika")
			.lastName("Musterfrau")
			.telephone("+43 1 5551234")
			.email("office@example.com")
			.scammer(false)
			.address(addressDetails())
			.build());
	}

	@Test
	void mapsAPersonWithoutAddressAndContactToDetailsWithNulls() {
		BusinessPartnerPerson placeholder = BusinessPartnerPerson.reconstitute().id(5).firstName("Max").lastName("M").build();

		BusinessPartnerDetails.Person details = (BusinessPartnerDetails.Person) mapper.toDetails(placeholder);

		assertThat(details.getAddress()).isNull();
		assertThat(details.getTelephone()).isNull();
		assertThat(details.getEmail()).isNull();
		assertThat(details.getScammer()).isFalse();
	}

	@Test
	void mapsAPersonToSummary() {
		assertThat(mapper.toSummary(person(address()))).isEqualTo(BusinessPartnerSummary.Person.builder()
			.id(5)
			.firstName("Max")
			.lastName("Mustermann")
			.scammer(true)
			.address(addressDetails())
			.build());
	}

	@Test
	void mapsACompanyToSummary() {
		assertThat(mapper.toSummary(company(null))).isEqualTo(BusinessPartnerSummary.Company.builder()
			.id(6)
			.name("Muster GmbH")
			.uid("ATU12345678")
			.firstName("Erika")
			.lastName("Musterfrau")
			.scammer(false)
			.build());
	}
}