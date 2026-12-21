package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.address;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountry;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressExtractionPort;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressFromShippingLabel;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerAddressChanged;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerNameChanged;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerPerson;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class BusinessPartnerAddressServiceTests {

	private final BusinessPartnerRepository repository = mock(BusinessPartnerRepository.class);
	private final BusinessPartnerAddressExtractionPort extractionPort = mock(BusinessPartnerAddressExtractionPort.class);
	private final ApplicationEventPublisher eventPublisher = mock(ApplicationEventPublisher.class);
	private final PlatformTransactionManager transactionManager = mock(PlatformTransactionManager.class);
	private final BusinessPartnerAddressService service = new BusinessPartnerAddressService(repository, extractionPort,
		new TransactionTemplate(transactionManager), new DomainEventPublisher(eventPublisher));

	@Test
	void appliesTheExtractedShippingLabelToThePartnerAndPublishesEvents() {
		byte[] image = {1, 2, 3};
		BusinessPartnerAddressFromShippingLabel label = BusinessPartnerAddressFromShippingLabel.builder()
			.firstName("Erika")
			.lastName("Musterfrau")
			.street("Hauptstrasse")
			.houseNumber("1a")
			.zipCode("1010")
			.city("Wien")
			.country(BusinessPartnerAddressCountry.builder().id(1).name("Austria").code("AT").sortOrder(1).build())
			.build();
		BusinessPartnerPerson person = BusinessPartnerPerson.reconstitute().id(5).firstName("Max").lastName("Mustermann").build();
		when(transactionManager.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
		when(extractionPort.extractAddress(image)).thenReturn(label);
		when(repository.getById(BusinessPartnerId.of(5))).thenReturn(person);
		when(repository.save(person)).thenReturn(person);

		service.extractAddressFromImage(5, image);

		assertThat(person.getFirstName()).isEqualTo("Erika");
		assertThat(person.getLastName()).isEqualTo("Musterfrau");
		assertThat(person.getAddress().getCity()).isEqualTo("Wien");
		verify(repository).save(person);
		ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
		verify(eventPublisher, atLeast(1)).publishEvent(captor.capture());
		assertThat(captor.getAllValues()).hasAtLeastOneElementOfType(BusinessPartnerNameChanged.class);
		assertThat(captor.getAllValues()).hasAtLeastOneElementOfType(BusinessPartnerAddressChanged.class);
	}
}