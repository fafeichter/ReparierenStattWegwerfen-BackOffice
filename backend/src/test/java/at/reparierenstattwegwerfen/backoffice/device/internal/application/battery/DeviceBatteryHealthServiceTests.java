package at.reparierenstattwegwerfen.backoffice.device.internal.application.battery;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.*;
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
class DeviceBatteryHealthServiceTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final DeviceBatteryStatusRepository batteryStatusRepository = mock(DeviceBatteryStatusRepository.class);
	private final ApplicationEventPublisher applicationEventPublisher = mock(ApplicationEventPublisher.class);
	private final DeviceBatteryHealthService service = new DeviceBatteryHealthService(deviceRepository,
		batteryStatusRepository, new DomainEventPublisher(applicationEventPublisher));

	private static DeviceBatteryStatus notReplaced() {
		return DeviceBatteryStatus.reconstitute()
			.id(1)
			.code(DeviceBatteryStatusCode.NOT_REPLACED)
			.name("Not replaced")
			.sortOrder(1)
			.build();
	}

	private static UpdateBatteryHealthCommand command(Integer capacity, Integer cycles) {
		return UpdateBatteryHealthCommand.builder().maximumCapacity(capacity).cycleCount(cycles).build();
	}

	private Device device(BatteryHealth health, DeviceBatteryStatus batteryStatus) {
		Device device = Device.reconstitute().id(7).batteryHealth(health).batteryStatus(batteryStatus).build();
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);
		return device;
	}

	private List<Object> publishedEvents() {
		ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
		verify(applicationEventPublisher, atLeast(0)).publishEvent(captor.capture());
		return captor.getAllValues();
	}

	@Test
	void returnsTheBatteryHealthOfTheDevice() {
		when(deviceRepository.getBatteryHealth(DeviceId.of(7))).thenReturn(new BatteryHealth(90, 100));

		assertThat(service.getBatteryHealth(7))
			.isEqualTo(DeviceBatteryHealthDetails.builder().maximumCapacity(90).cycleCount(100).build());
	}

	@Test
	void unchangedBatteryHealthChangesNothing() {
		device(new BatteryHealth(90, 100), notReplaced());

		service.updateBatteryHealth(7, command(90, 100), ACTOR);

		verify(deviceRepository, never()).save(any());
		verifyNoInteractions(applicationEventPublisher, batteryStatusRepository);
	}

	@Test
	void newBatteryHealthWithOutdatedStatusAlsoDerivesTheNewStatus() {
		Device device = device(new BatteryHealth(null, null), null);
		DeviceBatteryStatus derived = notReplaced();
		when(batteryStatusRepository.getByCode(DeviceBatteryStatusCode.NOT_REPLACED)).thenReturn(derived);

		service.updateBatteryHealth(7, command(90, 100), ACTOR);

		assertThat(device.getBatteryHealth()).isEqualTo(new BatteryHealth(90, 100));
		assertThat(device.getBatteryStatus()).isSameAs(derived);
		verify(deviceRepository).save(device);
		assertThat(publishedEvents()).hasSize(2)
			.hasAtLeastOneElementOfType(DeviceBatteryHealthChanged.class)
			.hasAtLeastOneElementOfType(DeviceBatteryStatusChanged.class);
	}

	@Test
	void newBatteryHealthWithUpToDateStatusKeepsTheStatus() {
		DeviceBatteryStatus current = notReplaced();
		Device device = device(new BatteryHealth(90, 100), current);

		service.updateBatteryHealth(7, command(92, 200), ACTOR);

		assertThat(device.getBatteryHealth()).isEqualTo(new BatteryHealth(92, 200));
		assertThat(device.getBatteryStatus()).isSameAs(current);
		verifyNoInteractions(batteryStatusRepository);
		assertThat(publishedEvents()).singleElement().isInstanceOf(DeviceBatteryHealthChanged.class);
	}

	@Test
	void clearingTheBatteryHealthClearsTheDerivedStatus() {
		Device device = device(new BatteryHealth(90, 100), notReplaced());

		service.updateBatteryHealth(7, command(null, null), ACTOR);

		assertThat(device.getBatteryHealth()).isEqualTo(new BatteryHealth(null, null));
		assertThat(device.getBatteryStatus()).isNull();
		verifyNoInteractions(batteryStatusRepository);
		verify(deviceRepository).save(device);
	}
}