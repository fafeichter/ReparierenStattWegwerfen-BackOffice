package at.reparierenstattwegwerfen.backoffice.device.internal.application.selling;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.DeviceAccessoriesChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling.SellingAccessories;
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
class DeviceSellingAccessoriesServiceTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final ApplicationEventPublisher applicationEventPublisher = mock(ApplicationEventPublisher.class);
	private final DeviceSellingAccessoriesService service = new DeviceSellingAccessoriesService(deviceRepository,
		new DomainEventPublisher(applicationEventPublisher));

	private Device deviceWith(SellingAccessories accessories) {
		Device device = Device.reconstitute().id(7).sellingAccessories(accessories).build();
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);
		return device;
	}

	private List<Object> publishedEvents() {
		ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
		verify(applicationEventPublisher, atLeast(0)).publishEvent(captor.capture());
		return captor.getAllValues();
	}

	@Test
	void returnsTheAccessoriesOfTheDevice() {
		when(deviceRepository.getSellingAccessories(DeviceId.of(7)))
			.thenReturn(new SellingAccessories(true, false, null));

		assertThat(service.getSellingAccessoriesForDevice(7)).isEqualTo(DeviceSellingAccessoriesDetails.builder()
			.charger(true)
			.chargingCable(false)
			.originalPackaging(null)
			.build());
	}

	@Test
	void changedAccessoriesAreSavedAndPublished() {
		Device device = deviceWith(new SellingAccessories(true, false, false));

		service.updateSellingAccessories(7, UpdateDeviceSellingAccessoriesCommand.builder()
			.charger(true)
			.chargingCable(true)
			.originalPackaging(false)
			.build(), ACTOR);

		assertThat(device.getSellingAccessories()).isEqualTo(new SellingAccessories(true, true, false));
		verify(deviceRepository).save(device);
		assertThat(publishedEvents()).singleElement().isInstanceOf(DeviceAccessoriesChanged.class);
	}

	@Test
	void unchangedAccessoriesAreNotSaved() {
		deviceWith(new SellingAccessories(true, false, false));

		service.updateSellingAccessories(7, UpdateDeviceSellingAccessoriesCommand.builder()
			.charger(true)
			.chargingCable(false)
			.originalPackaging(false)
			.build(), ACTOR);

		verify(deviceRepository, never()).save(any());
		verifyNoInteractions(applicationEventPublisher);
	}
}