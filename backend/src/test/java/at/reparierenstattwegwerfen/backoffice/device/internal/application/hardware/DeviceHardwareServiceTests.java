package at.reparierenstattwegwerfen.backoffice.device.internal.application.hardware;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.*;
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
class DeviceHardwareServiceTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final ApplicationEventPublisher applicationEventPublisher = mock(ApplicationEventPublisher.class);
	private final DeviceHardwareService service = new DeviceHardwareService(deviceRepository,
		new DomainEventPublisher(applicationEventPublisher));

	private Device device(SerialNumber serialNumber, HardwareConfig hardwareConfig) {
		Device device = Device.reconstitute().id(7).serialNumber(serialNumber).hardwareConfig(hardwareConfig).build();
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);
		return device;
	}

	private List<Object> publishedEvents() {
		ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
		verify(applicationEventPublisher, atLeast(0)).publishEvent(captor.capture());
		return captor.getAllValues();
	}

	@Test
	void changesTheSerialNumberSavesTheDeviceAndPublishesTheEvent() {
		Device device = device(SerialNumber.of("C02ABCDE1234"), null);

		service.updateSerialNumber(7, "c02zzzzz9999", ACTOR);

		assertThat(device.getSerialNumber()).isEqualTo(SerialNumber.of("C02ZZZZZ9999"));
		verify(deviceRepository).save(device);
		assertThat(publishedEvents()).singleElement().isInstanceOf(DeviceSerialNumberChanged.class);
	}

	@Test
	void blankSerialNumberClearsTheSerialNumber() {
		Device device = device(SerialNumber.of("C02ABCDE1234"), null);

		service.updateSerialNumber(7, " ", ACTOR);

		assertThat(device.getSerialNumber()).isNull();
		verify(deviceRepository).save(device);
	}

	@Test
	void sameSerialNumberChangesNothing() {
		device(SerialNumber.of("C02ABCDE1234"), null);

		service.updateSerialNumber(7, "C02ABCDE1234", ACTOR);

		verify(deviceRepository, never()).save(any());
		verifyNoInteractions(applicationEventPublisher);
	}

	@Test
	void changesTheHardwareConfigSavesTheDeviceAndPublishesOneEventPerChangedPart() {
		Device device = device(null, new HardwareConfig(1, 2, 3, 4));

		service.updateHardwareConfigOfDevice(7, UpdateHardwareConfigCommand.builder()
			.modelAppleSiliconId(10)
			.modelAppleSiliconUnifiedMemoryId(2)
			.modelStorageId(30)
			.modelColorId(4)
			.build(), ACTOR);

		assertThat(device.getHardwareConfig()).isEqualTo(new HardwareConfig(10, 2, 30, 4));
		verify(deviceRepository).save(device);
		assertThat(publishedEvents()).hasSize(2)
			.hasAtLeastOneElementOfType(DeviceAppleSiliconChanged.class)
			.hasAtLeastOneElementOfType(DeviceStorageChanged.class);
	}

	@Test
	void sameHardwareConfigChangesNothing() {
		device(null, new HardwareConfig(1, 2, 3, 4));

		service.updateHardwareConfigOfDevice(7, UpdateHardwareConfigCommand.builder()
			.modelAppleSiliconId(1)
			.modelAppleSiliconUnifiedMemoryId(2)
			.modelStorageId(3)
			.modelColorId(4)
			.build(), ACTOR);

		verify(deviceRepository, never()).save(any());
		verifyNoInteractions(applicationEventPublisher);
	}
}