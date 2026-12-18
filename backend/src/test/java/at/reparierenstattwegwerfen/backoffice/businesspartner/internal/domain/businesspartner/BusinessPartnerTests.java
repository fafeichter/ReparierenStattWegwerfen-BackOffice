package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountry;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressFromShippingLabel;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainEvent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class BusinessPartnerTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final BusinessPartnerAddressCountry austria = BusinessPartnerAddressCountry.builder()
		.id(1)
		.name("Austria")
		.code("AT")
		.build();

	private BusinessPartnerAddressFromShippingLabel label() {
		return BusinessPartnerAddressFromShippingLabel.builder()
			.firstName("Max")
			.lastName("Mustermann")
			.street("Hauptstrasse")
			.houseNumber("1")
			.zipCode("1010")
			.city("Wien")
			.country(austria)
			.build();
	}

	private BusinessPartnerPerson personWithId(Integer id, BusinessPartnerAddress address) {
		return BusinessPartnerPerson.reconstitute()
			.id(id)
			.firstName("Erika")
			.lastName("Musterfrau")
			.address(address)
			.build();
	}

	@Test
	void personNameIsFirstAndLastName() {
		assertThat(personWithId(1, null).getName()).isEqualTo("Erika Musterfrau");
	}

	@Test
	void companyNameIsCompanyName() {
		BusinessPartnerCompany company = BusinessPartnerCompany.create("ACME", "ATU123", "Max", "Mustermann", null, ACTOR);

		assertThat(company.getName()).isEqualTo("ACME");
		assertThat(company.getUid()).isEqualTo("ATU123");
		assertThat(company.getFirstName()).isEqualTo("Max");
		assertThat(company.getLastName()).isEqualTo("Mustermann");
		assertThat(company.getId()).isNull();
		assertThat(company.isScammer()).isFalse();
	}

	@Test
	void placeholderHasNoAddress() {
		BusinessPartnerPerson placeholder = BusinessPartnerPerson.createPlaceholder("Erika", "Musterfrau", ACTOR);

		assertThat(placeholder.getAddress()).isNull();
		assertThat(placeholder.getId()).isNull();
	}

	@Test
	void markAsScammerSetsFlagAndRecordsEvent() {
		BusinessPartnerPerson person = personWithId(5, null);

		person.markAsScammer(ACTOR);

		assertThat(person.isScammer()).isTrue();
		List<DomainEvent> events = person.pullDomainEvents();
		assertThat(events).hasSize(1);
		BusinessPartnerMarkedAsScammer event = (BusinessPartnerMarkedAsScammer) events.getFirst();
		assertThat(event.getBusinessPartnerId()).isEqualTo(5);
		assertThat(event.getActor()).isEqualTo(ACTOR);
	}

	@Test
	void unmarkAsScammerClearsFlagAndRecordsEvent() {
		BusinessPartnerPerson person = personWithId(5, null);
		person.markAsScammer(ACTOR);
		person.pullDomainEvents();

		person.unmarkAsScammer(ACTOR);

		assertThat(person.isScammer()).isFalse();
		assertThat(person.pullDomainEvents()).singleElement().isInstanceOf(BusinessPartnerUnmarkedAsScammer.class);
	}

	@Test
	void pullingEventsClearsThem() {
		BusinessPartnerPerson person = personWithId(5, null);
		person.markAsScammer(ACTOR);

		assertThat(person.pullDomainEvents()).hasSize(1);
		assertThat(person.pullDomainEvents()).isEmpty();
	}

	@Test
	void applyShippingLabelCreatesAddressWhenMissing() {
		BusinessPartnerPerson person = personWithId(5, null);

		person.applyShippingLabel(label(), ACTOR);

		assertThat(person.getFirstName()).isEqualTo("Max");
		assertThat(person.getLastName()).isEqualTo("Mustermann");
		assertThat(person.getAddress().getStreet()).isEqualTo("Hauptstrasse");
		assertThat(person.getAddress().getHouseNumber()).isEqualTo("1");
		assertThat(person.getAddress().getZipCode()).isEqualTo("1010");
		assertThat(person.getAddress().getCity()).isEqualTo("Wien");
		assertThat(person.getAddress().getCountry()).isEqualTo(austria);
		assertThat(person.getAddress().getId()).isNull();
	}

	@Test
	void applyShippingLabelUpdatesExistingAddressInPlace() {
		BusinessPartnerAddress existing = BusinessPartnerAddress.reconstitute()
			.id(9)
			.street("Old")
			.houseNumber("9")
			.zipCode("0000")
			.city("Nowhere")
			.build();
		BusinessPartnerPerson person = personWithId(5, existing);

		person.applyShippingLabel(label(), ACTOR);

		assertThat(person.getAddress()).isSameAs(existing);
		assertThat(existing.getId()).isEqualTo(9);
		assertThat(existing.getStreet()).isEqualTo("Hauptstrasse");
		assertThat(existing.getCountry()).isEqualTo(austria);
	}

	@Test
	void placeholderRecordsOnlyCreatedWithPersistedId() {
		BusinessPartnerPerson placeholder = BusinessPartnerPerson.createPlaceholder("Erika", "Musterfrau", ACTOR);

		List<DomainEvent> events = placeholder.pullDomainEvents(7);

		BusinessPartnerCreated created = (BusinessPartnerCreated) events.getFirst();
		assertThat(events).hasSize(1);
		assertThat(created.getBusinessPartnerId()).isEqualTo(7);
		assertThat(created.getActor()).isEqualTo(ACTOR);
	}

	@Test
	void createWithAddressRecordsCreatedThenAddressChanged() {
		BusinessPartnerAddress address = BusinessPartnerAddress.create("Hauptstrasse", "1", "1010", "Wien", austria);

		BusinessPartnerPerson person = BusinessPartnerPerson.create("Max", "Mustermann", address, ACTOR);
		person.restorePersistedAddress(BusinessPartnerAddress.reconstitute().id(11).build());

		List<DomainEvent> events = person.pullDomainEvents(7);

		assertThat(events).hasSize(2);
		assertThat(events.get(0)).isInstanceOf(BusinessPartnerCreated.class);
		BusinessPartnerAddressChanged addressChanged = (BusinessPartnerAddressChanged) events.get(1);
		assertThat(addressChanged.getBusinessPartnerId()).isEqualTo(7);
		assertThat(addressChanged.getBusinessPartnerAddressId()).isEqualTo(11);
	}

	@Test
	void companyCreationRecordsCreatedEvent() {
		BusinessPartnerCompany company = BusinessPartnerCompany.create("ACME", "ATU123", "Max", "Mustermann", null, ACTOR);

		assertThat(company.pullDomainEvents(3)).singleElement().isInstanceOf(BusinessPartnerCreated.class);
	}

	@Test
	void applyShippingLabelRecordsNameThenAddressChanged() {
		BusinessPartnerAddress address = BusinessPartnerAddress.reconstitute().id(11).build();
		BusinessPartnerPerson saved = personWithId(7, address);

		saved.applyShippingLabel(label(), Actor.system());

		List<DomainEvent> events = saved.pullDomainEvents();
		assertThat(events).hasSize(2);
		BusinessPartnerNameChanged nameChanged = (BusinessPartnerNameChanged) events.getFirst();
		assertThat(nameChanged.getBusinessPartnerId()).isEqualTo(7);
		assertThat(nameChanged.getFirstName()).isEqualTo("Max");
		assertThat(nameChanged.getLastName()).isEqualTo("Mustermann");
		assertThat(nameChanged.getActor().isSystem()).isTrue();
		assertThat(((BusinessPartnerAddressChanged) events.get(1)).getBusinessPartnerAddressId()).isEqualTo(11);
	}

	@Test
	void asGoodAsNewIdIsOne() {
		assertThat(BusinessPartner.AS_GOOD_AS_NEW_ID).isEqualTo(new BusinessPartnerId(1));
	}

	@Test
	void restorePersistedAddressLetsLazyEventsSeeTheGeneratedAddressId() {
		BusinessPartnerAddress unsaved = BusinessPartnerAddress.reconstitute().build();
		BusinessPartnerPerson person = BusinessPartnerPerson.create("Erika", "Musterfrau", unsaved, ACTOR);

		person.restorePersistedAddress(BusinessPartnerAddress.reconstitute().id(77).build());

		assertThat(person.getAddress().getId()).isEqualTo(77);
		List<DomainEvent> events = person.pullDomainEvents(42);
		assertThat(events).hasSize(2);
		assertThat(((BusinessPartnerAddressChanged) events.get(1)).getBusinessPartnerAddressId()).isEqualTo(77);
	}

	@Test
	void companyCreationKeepsContactDataAndRecordsAddressChangeWhenAddressGiven() {
		BusinessPartnerAddress address = BusinessPartnerAddress.reconstitute().id(5).build();

		BusinessPartnerCompany company = BusinessPartnerCompany.create("ACME", "ATU123", "Max", "Mustermann", address, ACTOR);

		assertThat(company.getUid()).isEqualTo("ATU123");
		assertThat(company.getTelephone()).isNull();
		assertThat(company.getEmail()).isNull();
		assertThat(company.getAddress()).isSameAs(address);
		assertThat(company.pullDomainEvents(3).stream().<Class<?>>map(DomainEvent::getClass).toList())
			.containsExactly(BusinessPartnerCreated.class, BusinessPartnerAddressChanged.class);
	}

	@Test
	void scammerFlagCanBeToggledRepeatedly() {
		BusinessPartnerPerson person = personWithId(7, null);

		person.markAsScammer(ACTOR);
		person.markAsScammer(ACTOR);
		assertThat(person.isScammer()).isTrue();

		person.unmarkAsScammer(ACTOR);
		assertThat(person.isScammer()).isFalse();
		assertThat(person.pullDomainEvents()).hasSize(3);
	}
}