package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountry;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.*;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.context.ApplicationEventPublisher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class BusinessPartnerServiceTests {

	private final BusinessPartnerRepository repository = mock(BusinessPartnerRepository.class);
	private final ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
	private BusinessPartnerService service;
	private BusinessPartnerPerson person;

	@BeforeEach
	void setUp() {
		service = new BusinessPartnerService(repository, new BusinessPartnerDetailsMapper(), new DomainEventPublisher(eventPublisher));
		person = BusinessPartnerPerson.reconstitute().id(5).firstName("Max").lastName("Mustermann").build();
		when(repository.getById(new BusinessPartnerId(5))).thenReturn(person);
		when(repository.save(person)).thenReturn(person);
	}

	@Test
	void markAsScammerSavesThenPublishesEvent() {
		service.markAsScammer(5, Actor.of("tester"));

		InOrder order = inOrder(repository, eventPublisher);
		order.verify(repository).save(person);
		ArgumentCaptor<Object> event = ArgumentCaptor.forClass(Object.class);
		order.verify(eventPublisher).publishEvent(event.capture());
		assertThat(person.isScammer()).isTrue();
		assertThat(event.getValue()).isInstanceOf(BusinessPartnerMarkedAsScammer.class);
	}

	@Test
	void unmarkAsScammerSavesThenPublishesEvent() {
		service.unmarkAsScammer(5, Actor.of("tester"));

		InOrder order = inOrder(repository, eventPublisher);
		order.verify(repository).save(person);
		ArgumentCaptor<Object> event = ArgumentCaptor.forClass(Object.class);
		order.verify(eventPublisher).publishEvent(event.capture());
		assertThat(person.isScammer()).isFalse();
		assertThat(event.getValue()).isInstanceOf(BusinessPartnerUnmarkedAsScammer.class);
	}

	@Test
	void lookupReturnsNamedIdRef() {
		BusinessPartner found = person;
		when(repository.getById(new BusinessPartnerId(5))).thenReturn(found);

		assertThat(service.getBusinessPartner(new BusinessPartnerId(5)).getName()).isEqualTo("Max Mustermann");
	}

	@Test
	void getDetailsMapsTheBusinessPartnerWithItsAddress() {
		when(repository.getByIdWithAddress(new BusinessPartnerId(5))).thenReturn(person);

		assertThat(service.getDetails(5)).isEqualTo(new BusinessPartnerDetailsMapper().toDetails(person));
	}

	@Test
	void getAddressLoadsOnlyTheAddress() {
		BusinessPartnerAddress address = BusinessPartnerAddress.reconstitute()
			.id(8)
			.city("Wien")
			.country(BusinessPartnerAddressCountry.builder().id(1).name("Austria").code("AT").sortOrder(1).build())
			.build();
		when(repository.getAddress(new BusinessPartnerId(5))).thenReturn(address);

		assertThat(service.getAddress(5))
			.isEqualTo(BusinessPartnerAddressDetails.builder().id(8).city("Wien").country("Austria").build());
		verify(repository, never()).getById(any());
		verify(repository, never()).getByIdWithAddress(any());
	}
}