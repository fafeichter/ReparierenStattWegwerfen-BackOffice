package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.mapper;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner.BusinessPartnerAddressDetails;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner.BusinessPartnerDetails;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner.BusinessPartnerSummary;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.dtos.*;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageResult;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class BusinessPartnerRestMapperTests {

	private final BusinessPartnerRestMapper mapper = new BusinessPartnerRestMapperImpl();

	private static BusinessPartnerAddressDetails address() {
		return BusinessPartnerAddressDetails.builder()
			.id(8)
			.street("Hauptstrasse")
			.houseNumber("1")
			.zipCode("1010")
			.city("Wien")
			.country("Austria")
			.build();
	}

	@Test
	void mapsAddressDetailsIntoTheAddressResponse() {
		BusinessPartnerAddressResponse response = mapper.toAddressResponse(address());

		assertThat(response).isEqualTo(BusinessPartnerAddressResponse.builder()
			.id(8)
			.street("Hauptstrasse")
			.houseNumber("1")
			.zipCode("1010")
			.city("Wien")
			.country("Austria")
			.build());
	}

	@Test
	void mapsPersonDetailsIntoAPersonDetailResponse() {
		BusinessPartnerDetails details = BusinessPartnerDetails.Person.builder()
			.id(5)
			.firstName("Erika")
			.lastName("Musterfrau")
			.telephone("+43 664 1234567")
			.email("erika@example.at")
			.scammer(true)
			.address(address())
			.build();

		BusinessPartnerDetailResponse response = mapper.toDetailResponse(details);

		assertThat(response).isInstanceOf(BusinessPartnerPersonDetailResponse.class);
		BusinessPartnerPersonDetailResponse person = (BusinessPartnerPersonDetailResponse) response;
		assertThat(person.getType()).isEqualTo(BusinessPartnerTypeResponse.PERSON);
		assertThat(person.getId()).isEqualTo(5);
		assertThat(person.getFirstName()).isEqualTo("Erika");
		assertThat(person.getLastName()).isEqualTo("Musterfrau");
		assertThat(person.getTelephone()).isEqualTo("+43 664 1234567");
		assertThat(person.getEmail()).isEqualTo("erika@example.at");
		assertThat(person.getScammer()).isTrue();
		assertThat(person.getAddress().getCity()).isEqualTo("Wien");
	}

	@Test
	void mapsCompanyDetailsIntoACompanyDetailResponse() {
		BusinessPartnerDetails details = BusinessPartnerDetails.Company.builder()
			.id(6)
			.name("ACME")
			.uid("ATU12345678")
			.firstName("Max")
			.lastName("Mustermann")
			.telephone("0664/1234567")
			.email("office@acme.at")
			.scammer(false)
			.address(address())
			.build();

		BusinessPartnerDetailResponse response = mapper.toDetailResponse(details);

		assertThat(response).isInstanceOf(BusinessPartnerCompanyDetailResponse.class);
		BusinessPartnerCompanyDetailResponse company = (BusinessPartnerCompanyDetailResponse) response;
		assertThat(company.getType()).isEqualTo(BusinessPartnerTypeResponse.COMPANY);
		assertThat(company.getName()).isEqualTo("ACME");
		assertThat(company.getUid()).isEqualTo("ATU12345678");
		assertThat(company.getFirstName()).isEqualTo("Max");
		assertThat(company.getLastName()).isEqualTo("Mustermann");
		assertThat(company.getTelephone()).isEqualTo("0664/1234567");
		assertThat(company.getEmail()).isEqualTo("office@acme.at");
		assertThat(company.getScammer()).isFalse();
		assertThat(company.getAddress().getCountry()).isEqualTo("Austria");
	}

	@Test
	void mapsSummariesIntoPersonAndCompanyResponses() {
		BusinessPartnerResponse person = mapper.toSummaryResponse(BusinessPartnerSummary.Person.builder()
			.id(5)
			.firstName("Erika")
			.lastName("Musterfrau")
			.scammer(false)
			.address(address())
			.build());
		BusinessPartnerResponse company = mapper.toSummaryResponse(BusinessPartnerSummary.Company.builder()
			.id(6)
			.name("ACME")
			.uid("ATU12345678")
			.scammer(true)
			.build());

		assertThat(person).isInstanceOf(BusinessPartnerPersonResponse.class);
		assertThat(((BusinessPartnerPersonResponse) person).getFirstName()).isEqualTo("Erika");
		assertThat(((BusinessPartnerPersonResponse) person).getAddress().getZipCode()).isEqualTo("1010");
		assertThat(company).isInstanceOf(BusinessPartnerCompanyResponse.class);
		assertThat(((BusinessPartnerCompanyResponse) company).getName()).isEqualTo("ACME");
		assertThat(((BusinessPartnerCompanyResponse) company).getScammer()).isTrue();
		assertThat(((BusinessPartnerCompanyResponse) company).getAddress()).isNull();
	}

	@Test
	void mapsAPageOfSummariesKeepingPagingInformation() {
		PageQuery query = new PageQuery(1, 2, List.of());
		PageResult<BusinessPartnerSummary> result = new PageResult<>(List.of(
			BusinessPartnerSummary.Person.builder().id(5).firstName("Erika").build(),
			BusinessPartnerSummary.Company.builder().id(6).name("ACME").build()), query, 7);

		Page<BusinessPartnerResponse> page = mapper.toSummaryResponsePage(result);

		assertThat(page.getTotalElements()).isEqualTo(7);
		assertThat(page.getNumber()).isEqualTo(1);
		assertThat(page.getSize()).isEqualTo(2);
		assertThat(page.getContent()).hasSize(2);
		assertThat(page.getContent().getFirst()).isInstanceOf(BusinessPartnerPersonResponse.class);
		assertThat(page.getContent().getLast()).isInstanceOf(BusinessPartnerCompanyResponse.class);
	}
}