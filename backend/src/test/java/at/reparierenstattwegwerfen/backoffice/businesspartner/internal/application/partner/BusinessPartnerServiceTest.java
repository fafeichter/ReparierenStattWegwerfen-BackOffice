package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.BusinessPartnerEventPublisher;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartner;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerMarkedAsScammer;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerPerson;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerRepository;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerUnmarkedAsScammer;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.context.ApplicationEventPublisher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class BusinessPartnerServiceTest {

	private final BusinessPartnerRepository repository = mock(BusinessPartnerRepository.class);
	private final ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);
	private BusinessPartnerService service;
	private BusinessPartnerPerson person;

	@BeforeEach
	void setUp() {
		service = new BusinessPartnerService(repository, new BusinessPartnerViewMapper(), new BusinessPartnerEventPublisher(events));
		person = BusinessPartnerPerson.reconstitute().id(5).firstName("Max").lastName("Mustermann").build();
		when(repository.getById(5)).thenReturn(person);
		when(repository.save(person)).thenReturn(person);
	}

	@Test
	void markAsScammerSavesThenPublishesEvent() {
		service.markAsScammer(5, Actor.of("tester"));

		InOrder order = inOrder(repository, events);
		order.verify(repository).save(person);
		ArgumentCaptor<Object> event = ArgumentCaptor.forClass(Object.class);
		order.verify(events).publishEvent(event.capture());
		assertThat(person.getScammer()).isTrue();
		assertThat(event.getValue()).isInstanceOf(BusinessPartnerMarkedAsScammer.class);
	}

	@Test
	void unmarkAsScammerSavesThenPublishesEvent() {
		service.unmarkAsScammer(5, Actor.of("tester"));

		InOrder order = inOrder(repository, events);
		order.verify(repository).save(person);
		ArgumentCaptor<Object> event = ArgumentCaptor.forClass(Object.class);
		order.verify(events).publishEvent(event.capture());
		assertThat(person.getScammer()).isFalse();
		assertThat(event.getValue()).isInstanceOf(BusinessPartnerUnmarkedAsScammer.class);
	}

	@Test
	void lookupReturnsNamedIdRef() {
		BusinessPartner found = person;
		when(repository.getById(5)).thenReturn(found);

		assertThat(service.getBusinessPartner(5).getName()).isEqualTo("Max Mustermann");
	}
}