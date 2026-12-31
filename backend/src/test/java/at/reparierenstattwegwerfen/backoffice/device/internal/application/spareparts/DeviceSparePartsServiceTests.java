package at.reparierenstattwegwerfen.backoffice.device.internal.application.spareparts;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePart;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePartRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartAdded;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartDeleted;
import at.reparierenstattwegwerfen.backoffice.model.ModelApi;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.*;
import at.reparierenstattwegwerfen.backoffice.sparepart.SparePartApi;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceSparePartsServiceTests {

	private static final Actor ACTOR = Actor.of("tester");
	private static final LocalDateTime DATE = LocalDateTime.of(2026, 12, 3, 9, 45);

	private final DeviceInstalledSparePartRepository sparePartRepository =
		mock(DeviceInstalledSparePartRepository.class);
	private final SparePartApi sparePartApi = mock(SparePartApi.class);
	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final ModelApi modelApi = mock(ModelApi.class);
	private final ApplicationEventPublisher applicationEventPublisher = mock(ApplicationEventPublisher.class);
	private final DeviceSparePartsService service = new DeviceSparePartsService(sparePartRepository, sparePartApi,
		deviceRepository, modelApi, new DomainEventPublisher(applicationEventPublisher));

	private static DeviceInstalledSparePart installed(int id, int sparePartId, String price) {
		return DeviceInstalledSparePart.reconstitute()
			.id(id)
			.deviceId(DeviceId.of(7))
			.sparePartId(sparePartId)
			.priceNet(Money.of(price))
			.date(DATE)
			.build();
	}

	private List<Object> publishedEvents() {
		ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
		verify(applicationEventPublisher, atLeast(0)).publishEvent(captor.capture());
		return captor.getAllValues();
	}

	@Test
	void loadsTheInstalledSparePartsWithTheirNames() {
		when(sparePartRepository.findAllByDeviceId(DeviceId.of(7))).thenReturn(List.of(installed(5, 3, "49.90")));
		when(sparePartApi.getSparePartById(3)).thenReturn(new NamedIdRef(3, "Battery"));

		assertThat(service.load(7)).containsExactly(DeviceSparePartSummary.builder()
			.deviceSparePartId(5)
			.name("Battery")
			.priceNetto(new BigDecimal("49.90"))
			.date(DATE)
			.build());
	}

	@Test
	void returnsASingleInstalledSparePartWithItsName() {
		when(sparePartRepository.getById(5)).thenReturn(installed(5, 3, "49.90"));
		when(sparePartApi.getSparePartById(3)).thenReturn(new NamedIdRef(3, "Battery"));

		assertThat(service.getDeviceSparePart(5)).isEqualTo(DeviceSparePartSummary.builder()
			.deviceSparePartId(5)
			.name("Battery")
			.priceNetto(new BigDecimal("49.90"))
			.date(DATE)
			.build());
	}

	@Test
	void availableSparePartsExcludeTheAlreadyInstalledOnes() {
		when(sparePartRepository.findAllByDeviceId(DeviceId.of(7)))
			.thenReturn(List.of(installed(5, 3, "49.90"), installed(6, 4, "10.00")));
		when(deviceRepository.getById(DeviceId.of(7)))
			.thenReturn(Device.reconstitute().id(7).modelId(ModelId.of(2)).build());
		when(modelApi.getModelSeries(ModelId.of(2))).thenReturn(new NamedIdRef(9, "MacBook Pro"));
		when(sparePartApi.getSparePartsForModelSeriesExcluding(9, Set.of(3, 4)))
			.thenReturn(List.of(new NamedIdRef(8, "Display")));

		assertThat(service.getAvailableSparePartsForDevice(7)).containsExactly(new NamedIdRef(8, "Display"));
	}

	@Test
	void installsASparePartAndPublishesTheEventWithThePersistedId() {
		when(sparePartRepository.save(any(DeviceInstalledSparePart.class))).thenReturn(installed(5, 3, "49.90"));

		service.addDeviceSparePart(7, AddDeviceSparePartCommand.builder()
			.sparePartId(3)
			.priceNetto(new BigDecimal("49.90"))
			.build(), ACTOR);

		ArgumentCaptor<DeviceInstalledSparePart> saved = ArgumentCaptor.forClass(DeviceInstalledSparePart.class);
		verify(sparePartRepository).save(saved.capture());
		assertThat(saved.getValue().getDeviceId()).isEqualTo(DeviceId.of(7));
		assertThat(saved.getValue().getSparePartId()).isEqualTo(3);
		assertThat(saved.getValue().getPriceNet()).isEqualTo(Money.of("49.90"));
		assertThat(publishedEvents()).singleElement().isInstanceOf(DeviceSparePartAdded.class);
	}

	@Test
	void removesASparePartAndPublishesTheEvent() {
		when(sparePartRepository.getById(5)).thenReturn(installed(5, 3, "49.90"));
		when(sparePartApi.getSparePartById(3)).thenReturn(new NamedIdRef(3, "Battery"));

		service.deleteDeviceSparePart(7, 5, ACTOR);

		verify(sparePartRepository).deleteById(5);
		assertThat(publishedEvents()).singleElement().isInstanceOf(DeviceSparePartDeleted.class);
	}
}