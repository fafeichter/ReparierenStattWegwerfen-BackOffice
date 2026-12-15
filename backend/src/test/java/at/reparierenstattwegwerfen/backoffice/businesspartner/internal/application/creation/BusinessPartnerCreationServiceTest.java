package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.creation;

import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerCompanyCommand;
import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerPersonCommand;
import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerPlaceholderCommand;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.BusinessPartnerEventPublisher;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountry;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountryRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartner;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerAddress;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerAddressChanged;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerCompany;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerCreated;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerPerson;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class BusinessPartnerCreationServiceTest {

	private static final Actor ACTOR = Actor.of("tester");

	private final BusinessPartnerRepository repository = mock(BusinessPartnerRepository.class);
	private final BusinessPartnerAddressCountryRepository countryRepository = mock(BusinessPartnerAddressCountryRepository.class);
	private final ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
	private BusinessPartnerCreationService service;

	@BeforeEach
	void setUp() {
		service = new BusinessPartnerCreationService(repository, countryRepository, new BusinessPartnerEventPublisher(events));
		BusinessPartnerAddressCountry austria = BusinessPartnerAddressCountry.builder().id(1).name("Austria").code("AT").build();
		when(countryRepository.getById(1)).thenReturn(austria);
		when(repository.save(any(BusinessPartner.class))).thenAnswer(invocation -> persisted(invocation.getArgument(0)));
	}

	private BusinessPartner persisted(BusinessPartner partner) {
		BusinessPartnerAddress address = partner.getAddress() == null ? null : BusinessPartnerAddress.reconstitute()
			.id(77)
			.street(partner.getAddress().getStreet())
			.country(partner.getAddress().getCountry())
			.build();
		return switch (partner) {
			case BusinessPartnerPerson person -> BusinessPartnerPerson.reconstitute()
				.id(42).firstName(person.getFirstName()).lastName(person.getLastName()).address(address).build();
			case BusinessPartnerCompany company -> BusinessPartnerCompany.reconstitute()
				.id(42).name(company.getName()).uid(company.getUid()).firstName(company.getFirstName())
				.lastName(company.getLastName()).address(address).build();
		};
	}

	private List<Object> publishedEvents() {
		ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
		verify(events, org.mockito.Mockito.atLeast(0)).publishEvent(captor.capture());
		return captor.getAllValues();
	}

	@Test
	void createsPlaceholderAndPublishesOnlyCreated() {
		Integer id = service.createBusinessPartnerPlaceholder(
			CreateBusinessPartnerPlaceholderCommand.builder().firstName("Erika").lastName("Musterfrau").build(), ACTOR);

		assertThat(id).isEqualTo(42);
		assertThat(publishedEvents()).singleElement().isInstanceOf(BusinessPartnerCreated.class);
	}

	@Test
	void createsPersonWithAddressAndPublishesCreatedThenAddressChanged() {
		CreateBusinessPartnerPersonCommand command = CreateBusinessPartnerPersonCommand.builder()
			.person(CreateBusinessPartnerPersonCommand.Person.builder().firstName("Max").lastName("Mustermann").build())
			.address(CreateBusinessPartnerPersonCommand.Address.builder()
				.street("Hauptstrasse").houseNumber("1").zipCode("1010").city("Wien").countryId(1).build())
			.build();

		Integer id = service.createBusinessPartnerPerson(command, ACTOR);

		assertThat(id).isEqualTo(42);
		ArgumentCaptor<BusinessPartner> saved = ArgumentCaptor.forClass(BusinessPartner.class);
		verify(repository).save(saved.capture());
		assertThat(saved.getValue().getFirstName()).isEqualTo("Max");
		assertThat(saved.getValue().getAddress().getStreet()).isEqualTo("Hauptstrasse");
		assertThat(saved.getValue().getAddress().getCountry().getCode()).isEqualTo("AT");
		List<Object> published = publishedEvents();
		assertThat(published).hasSize(2);
		assertThat(published.get(0)).isInstanceOf(BusinessPartnerCreated.class);
		assertThat(((BusinessPartnerAddressChanged) published.get(1)).getBusinessPartnerAddressId()).isEqualTo(77);
	}

	@Test
	void createsCompanyWithContactPerson() {
		CreateBusinessPartnerCompanyCommand command = CreateBusinessPartnerCompanyCommand.builder()
			.company(CreateBusinessPartnerCompanyCommand.Company.builder().name("ACME").uid("ATU1").build())
			.contactPerson(CreateBusinessPartnerCompanyCommand.ContactPerson.builder().firstName("Max").lastName("Mustermann").build())
			.address(CreateBusinessPartnerCompanyCommand.Address.builder()
				.street("Hauptstrasse").houseNumber("1").zipCode("1010").city("Wien").countryId(1).build())
			.build();

		service.createBusinessPartnerCompany(command, ACTOR);

		ArgumentCaptor<BusinessPartner> saved = ArgumentCaptor.forClass(BusinessPartner.class);
		verify(repository).save(saved.capture());
		BusinessPartnerCompany company = (BusinessPartnerCompany) saved.getValue();
		assertThat(company.getName()).isEqualTo("ACME");
		assertThat(company.getUid()).isEqualTo("ATU1");
		assertThat(company.getFirstName()).isEqualTo("Max");
		assertThat(publishedEvents()).hasSize(2);
	}

	@Test
	void asGoodAsNewBusinessPartnerIsOne() {
		assertThat(service.getAsGoodAsNewBusinessPartnerId()).isEqualTo(1);
	}
}