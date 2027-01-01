package at.reparierenstattwegwerfen.backoffice.device.internal.application.selling;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerLookupApi;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingDateChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingDetailsChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingPriceChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.SellingDetails;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.*;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceSellingServiceTests {

	private static final Actor ACTOR = Actor.of("tester");
	private static final LocalDate SELLING_DATE = LocalDate.of(2026, 12, 5);

	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final BusinessPartnerLookupApi businessPartnerLookupApi = mock(BusinessPartnerLookupApi.class);
	private final ApplicationEventPublisher applicationEventPublisher = mock(ApplicationEventPublisher.class);
	private final DeviceSellingService service = new DeviceSellingService(deviceRepository, businessPartnerLookupApi,
		new DomainEventPublisher(applicationEventPublisher));

	private Device device(BusinessPartnerId buyerId, SellingDetails sellingDetails) {
		Device device = Device.reconstitute()
			.id(7)
			.buyerBusinessPartnerId(buyerId)
			.sellingDetails(sellingDetails)
			.build();
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);
		return device;
	}

	private List<Object> publishedEvents() {
		ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
		verify(applicationEventPublisher, atLeast(0)).publishEvent(captor.capture());
		return captor.getAllValues();
	}

	@Test
	void returnsTheSellingDetailsWithTheBuyer() {
		device(BusinessPartnerId.of(22), new SellingDetails(SELLING_DATE, Money.of("700")));
		when(businessPartnerLookupApi.getBusinessPartner(BusinessPartnerId.of(22)))
			.thenReturn(new NamedIdRef(22, "Erika Musterfrau"));

		DeviceSellingDetails details = service.getDeviceSellingDetails(7);

		assertThat(details.getPrice()).isEqualByComparingTo("700");
		assertThat(details.getDate()).isEqualTo(SELLING_DATE);
		assertThat(details.getBuyer()).isEqualTo(new NamedIdRef(22, "Erika Musterfrau"));
	}

	@Test
	void returnsTheSellingDetailsWithoutBuyer() {
		device(null, null);

		DeviceSellingDetails details = service.getDeviceSellingDetails(7);

		assertThat(details.getPrice()).isNull();
		assertThat(details.getDate()).isNull();
		assertThat(details.getBuyer()).isNull();
		verifyNoInteractions(businessPartnerLookupApi);
	}

	@Test
	void returnsTheBuyer() {
		when(deviceRepository.getBuyerId(DeviceId.of(7))).thenReturn(BusinessPartnerId.of(22));
		when(businessPartnerLookupApi.getBusinessPartner(BusinessPartnerId.of(22)))
			.thenReturn(new NamedIdRef(22, "Erika Musterfrau"));

		assertThat(service.getBuyer(7)).isEqualTo(new NamedIdRef(22, "Erika Musterfrau"));
	}

	@Test
	void returnsNoBuyerWithoutLookingItUpWhenNoneIsSet() {
		when(deviceRepository.getBuyerId(DeviceId.of(7))).thenReturn(null);

		assertThat(service.getBuyer(7)).isNull();
		verifyNoInteractions(businessPartnerLookupApi);
	}

	@Test
	void changedSellingDetailsAreSavedAndPublished() {
		Device device = device(null, null);

		service.setSellingDetails(7, SetDeviceSellingDetailsCommand.builder()
			.sellingDate(SELLING_DATE)
			.sellingPrice(new BigDecimal("700"))
			.build(), ACTOR);

		assertThat(device.getSellingDetails()).isEqualTo(new SellingDetails(SELLING_DATE, Money.of("700")));
		verify(deviceRepository).save(device);
		assertThat(publishedEvents()).hasSize(3)
			.hasAtLeastOneElementOfType(DeviceSellingDateChanged.class)
			.hasAtLeastOneElementOfType(DeviceSellingPriceChanged.class)
			.hasAtLeastOneElementOfType(DeviceSellingDetailsChanged.class);
	}

	@Test
	void settingASellingDateWithoutPriceKeepsThePriceEmpty() {
		Device device = device(null, null);

		service.setSellingDetails(7, SetDeviceSellingDetailsCommand.builder().sellingDate(SELLING_DATE).build(), ACTOR);

		assertThat(device.getSellingDetails()).isEqualTo(new SellingDetails(SELLING_DATE, null));
	}

	@Test
	void unchangedSellingDetailsAreNotSaved() {
		device(null, new SellingDetails(SELLING_DATE, Money.of("700")));

		service.setSellingDetails(7, SetDeviceSellingDetailsCommand.builder()
			.sellingDate(SELLING_DATE)
			.sellingPrice(new BigDecimal("700.00"))
			.build(), ACTOR);

		verify(deviceRepository, never()).save(any());
		verifyNoInteractions(applicationEventPublisher);
	}
}