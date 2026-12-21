package at.reparierenstattwegwerfen.backoffice.device.internal.application.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerCreationApi;
import at.reparierenstattwegwerfen.backoffice.businesspartner.CreateBusinessPartnerCompanyCommand;
import at.reparierenstattwegwerfen.backoffice.crossdomainevents.DeviceBuyerAssigned;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceBusinessPartnerCompanyServiceTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final BusinessPartnerCreationApi creationApi = mock(BusinessPartnerCreationApi.class);
	private final BusinessPartnerBuyerCommandMapper mapper = mock(BusinessPartnerBuyerCommandMapper.class);
	private final ApplicationEventPublisher applicationEventPublisher = mock(ApplicationEventPublisher.class);
	private final DeviceBusinessPartnerCompanyService service = new DeviceBusinessPartnerCompanyService(deviceRepository,
		creationApi, mapper, new DomainEventPublisher(applicationEventPublisher));

	private List<Object> publishedEvents() {
		ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
		verify(applicationEventPublisher, atLeast(0)).publishEvent(captor.capture());
		return captor.getAllValues();
	}

	@Test
	void createsTheBusinessPartnerAndAssignsItAsBuyerOfTheDevice() {
		CreateBusinessPartnerCompanyBuyerCommand command = mock(CreateBusinessPartnerCompanyBuyerCommand.class);
		CreateBusinessPartnerCompanyCommand published = mock(CreateBusinessPartnerCompanyCommand.class);
		Device device = Device.reconstitute().id(7).build();
		when(mapper.toPublishedCommand(command)).thenReturn(published);
		when(creationApi.createBusinessPartnerCompany(published, ACTOR)).thenReturn(BusinessPartnerId.of(31));
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);

		service.createBusinessPartnerCompanyBuyerForDevice(7, command, ACTOR);

		assertThat(device.getBuyerBusinessPartnerId()).isEqualTo(BusinessPartnerId.of(31));
		verify(deviceRepository).save(device);
		assertThat(publishedEvents()).singleElement().isInstanceOf(DeviceBuyerAssigned.class);
	}
}