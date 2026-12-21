package at.reparierenstattwegwerfen.backoffice.device.internal.application.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerCreationApi;
import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerLookupApi;
import at.reparierenstattwegwerfen.backoffice.crossdomainevents.DeviceBuyerAssigned;
import at.reparierenstattwegwerfen.backoffice.crossdomainevents.DeviceBuyerRemoved;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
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
class DeviceBusinessPartnerServiceTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final BusinessPartnerCreationApi creationApi = mock(BusinessPartnerCreationApi.class);
	private final BusinessPartnerLookupApi lookupApi = mock(BusinessPartnerLookupApi.class);
	private final ApplicationEventPublisher applicationEventPublisher = mock(ApplicationEventPublisher.class);
	private final DeviceBusinessPartnerService service = new DeviceBusinessPartnerService(deviceRepository,
		creationApi, lookupApi, new DomainEventPublisher(applicationEventPublisher));

	private List<Object> publishedEvents() {
		ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
		verify(applicationEventPublisher, atLeast(0)).publishEvent(captor.capture());
		return captor.getAllValues();
	}

	@Test
	void listsTheSoldAndTheBoughtDevicesOfABusinessPartner() {
		BusinessPartnerId partnerId = BusinessPartnerId.of(21);
		Device sold = Device.reconstitute().id(1).build();
		Device bought = Device.reconstitute().id(2).build();
		when(deviceRepository.findAllBySeller(partnerId)).thenReturn(List.of(sold));
		when(deviceRepository.findAllByBuyer(partnerId)).thenReturn(List.of(bought));

		assertThat(service.getDevicesOfBusinessPartner(21)).isEqualTo(DeviceBusinessPartnersDetails.builder()
			.soldDevices(List.of(NamedIdRef.from(sold)))
			.boughtDevices(List.of(NamedIdRef.from(bought)))
			.build());
	}

	@Test
	void setsTheAsGoodAsNewBusinessPartnerAsBuyerAndReturnsIt() {
		Device device = Device.reconstitute().id(7).build();
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);
		when(creationApi.getAsGoodAsNewBusinessPartnerId()).thenReturn(BusinessPartnerId.of(1));
		when(lookupApi.getBusinessPartner(BusinessPartnerId.of(1))).thenReturn(new NamedIdRef(1, "As good as new"));

		NamedIdRef buyer = service.setBuyerToAsGoodAsNew(7, ACTOR);

		assertThat(buyer).isEqualTo(new NamedIdRef(1, "As good as new"));
		assertThat(device.getBuyerBusinessPartnerId()).isEqualTo(BusinessPartnerId.of(1));
		verify(deviceRepository).save(device);
		assertThat(publishedEvents()).singleElement().isInstanceOf(DeviceBuyerAssigned.class);
	}

	@Test
	void unsetsTheBuyerAndPublishesTheEvent() {
		Device device = Device.reconstitute().id(7).buyerBusinessPartnerId(BusinessPartnerId.of(22)).build();
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);

		service.unsetBuyer(7, ACTOR);

		assertThat(device.getBuyerBusinessPartnerId()).isNull();
		verify(deviceRepository).save(device);
		assertThat(publishedEvents()).singleElement().isInstanceOf(DeviceBuyerRemoved.class);
	}
}