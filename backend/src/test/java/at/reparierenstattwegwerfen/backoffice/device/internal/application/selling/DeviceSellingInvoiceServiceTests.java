package at.reparierenstattwegwerfen.backoffice.device.internal.application.selling;

import at.reparierenstattwegwerfen.backoffice.accounting.AccountingApi;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceSellingInvoiceNumberAssigned;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceSold;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceSellingInvoiceServiceTests {

	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final AccountingApi accountingApi = mock(AccountingApi.class);
	private final ApplicationEventPublisher applicationEventPublisher = mock(ApplicationEventPublisher.class);
	private final DeviceSellingInvoiceService service = new DeviceSellingInvoiceService(deviceRepository,
		accountingApi, new DomainEventPublisher(applicationEventPublisher));

	private static DeviceSold soldEvent() {
		return new DeviceSold(Actor.of("tester"), 7, 5, 6);
	}

	private Device deviceWithInvoiceNumber(Integer invoiceNumber) {
		Device device = Device.reconstitute().id(7).invoiceNumber(invoiceNumber).build();
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);
		return device;
	}

	private List<Object> publishedEvents() {
		ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
		verify(applicationEventPublisher, atLeast(0)).publishEvent(captor.capture());
		return captor.getAllValues();
	}

	@Test
	void returnsTheInvoiceNumberOfTheDevice() {
		deviceWithInvoiceNumber(2026042);

		assertThat(service.getDeviceSellingInvoiceNumber(7)).isEqualTo(2026042);
	}

	@Test
	void aSoldDeviceWithoutInvoiceNumberGetsTheNextOne() {
		Device device = deviceWithInvoiceNumber(null);
		when(accountingApi.requestNextInvoiceNumber()).thenReturn(2026043);

		service.assignInvoiceNumber(soldEvent());

		assertThat(device.getInvoiceNumber()).isEqualTo(2026043);
		verify(deviceRepository).save(device);
		assertThat(publishedEvents()).singleElement().isInstanceOf(DeviceSellingInvoiceNumberAssigned.class);
	}

	@Test
	void aSoldDeviceWithInvoiceNumberKeepsIt() {
		Device device = deviceWithInvoiceNumber(2026042);

		service.assignInvoiceNumber(soldEvent());

		assertThat(device.getInvoiceNumber()).isEqualTo(2026042);
		verifyNoInteractions(accountingApi, applicationEventPublisher);
		verify(deviceRepository, never()).save(any());
	}
}