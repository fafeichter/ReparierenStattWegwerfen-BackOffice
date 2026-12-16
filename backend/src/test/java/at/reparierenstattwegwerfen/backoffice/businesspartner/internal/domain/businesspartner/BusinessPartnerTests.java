package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountry;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressFromShippingLabel;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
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
		BusinessPartnerCompany company = BusinessPartnerCompany.create("ACME", "ATU123", "Max", "Mustermann", null);

		assertThat(company.getName()).isEqualTo("ACME");
		assertThat(company.getUid()).isEqualTo("ATU123");
		assertThat(company.getFirstName()).isEqualTo("Max");
		assertThat(company.getLastName()).isEqualTo("Mustermann");
		assertThat(company.getId()).isNull();
		assertThat(company.getScammer()).isNull();
	}

	@Test
	void placeholderHasNoAddress() {
		BusinessPartnerPerson placeholder = BusinessPartnerPerson.createPlaceholder("Erika", "Musterfrau");

		assertThat(placeholder.getAddress()).isNull();
		assertThat(placeholder.getId()).isNull();
	}

	@Test
	void markAsScammerSetsFlagAndRecordsEvent() {
		BusinessPartnerPerson person = personWithId(5, null);

		person.markAsScammer(ACTOR);

		assertThat(person.getScammer()).isTrue();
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

		assertThat(person.getScammer()).isFalse();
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

		person.applyShippingLabel(label());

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

		person.applyShippingLabel(label());

		assertThat(person.getAddress()).isSameAs(existing);
		assertThat(existing.getId()).isEqualTo(9);
		assertThat(existing.getStreet()).isEqualTo("Hauptstrasse");
		assertThat(existing.getCountry()).isEqualTo(austria);
	}

	@Test
	void recordCreationWithoutAddressRecordsOnlyCreated() {
		BusinessPartnerPerson saved = personWithId(7, null);

		saved.recordCreation(ACTOR);

		assertThat(saved.pullDomainEvents()).singleElement().isInstanceOf(BusinessPartnerCreated.class);
	}

	@Test
	void recordCreationWithAddressRecordsCreatedThenAddressChanged() {
		BusinessPartnerAddress address = BusinessPartnerAddress.reconstitute().id(11).build();
		BusinessPartnerPerson saved = personWithId(7, address);

		saved.recordCreation(ACTOR);

		List<DomainEvent> events = saved.pullDomainEvents();
		assertThat(events).hasSize(2);
		assertThat(events.get(0)).isInstanceOf(BusinessPartnerCreated.class);
		BusinessPartnerAddressChanged addressChanged = (BusinessPartnerAddressChanged) events.get(1);
		assertThat(addressChanged.getBusinessPartnerAddressId()).isEqualTo(11);
		assertThat(addressChanged.getBusinessPartnerId()).isEqualTo(7);
	}

	@Test
	void recordShippingLabelAppliedRecordsNameThenAddressChanged() {
		BusinessPartnerAddress address = BusinessPartnerAddress.reconstitute().id(11).build();
		BusinessPartnerPerson saved = personWithId(7, address);
		saved.applyShippingLabel(label());

		saved.recordShippingLabelApplied(Actor.system());

		List<DomainEvent> events = saved.pullDomainEvents();
		assertThat(events).hasSize(2);
		BusinessPartnerNameChanged nameChanged = (BusinessPartnerNameChanged) events.get(0);
		assertThat(nameChanged.getFirstName()).isEqualTo("Max");
		assertThat(nameChanged.getLastName()).isEqualTo("Mustermann");
		assertThat(nameChanged.getActor().isSystem()).isTrue();
		assertThat(events.get(1)).isInstanceOf(BusinessPartnerAddressChanged.class);
	}

	@Test
	void asGoodAsNewIdIsOne() {
		assertThat(BusinessPartner.AS_GOOD_AS_NEW_ID).isEqualTo(1);
	}
}