package at.reparierenstattwegwerfen.backoffice.device.internal.application.buying;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerLookupApi;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceBuyingDetailsServiceTests {

	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final BusinessPartnerLookupApi lookupApi = mock(BusinessPartnerLookupApi.class);
	private final DeviceBuyingDetailsService service = new DeviceBuyingDetailsService(deviceRepository, lookupApi);

	@Test
	void assemblesTheBuyingDetailsWithTheSeller() {
		Device device = Device.reconstitute()
			.id(7)
			.url(AdUrl.of("https://www.willhaben.at/iad/object?adId=1"))
			.purchasePrice(Money.of("450"))
			.sellerBusinessPartnerId(BusinessPartnerId.of(21))
			.buyingDate(LocalDate.of(2026, 11, 2))
			.build();
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);
		when(lookupApi.getBusinessPartner(BusinessPartnerId.of(21))).thenReturn(new NamedIdRef(21, "Erika Musterfrau"));

		assertThat(service.getDeviceBuyingDetails(7)).isEqualTo(DeviceBuyingDetails.builder()
			.url("https://www.willhaben.at/iad/object?adId=1")
			.price(new BigDecimal("450.00"))
			.seller(new NamedIdRef(21, "Erika Musterfrau"))
			.date(LocalDate.of(2026, 11, 2))
			.build());
	}
}