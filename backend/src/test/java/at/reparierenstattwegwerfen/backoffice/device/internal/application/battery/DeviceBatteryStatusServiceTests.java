package at.reparierenstattwegwerfen.backoffice.device.internal.application.battery;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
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
class DeviceBatteryStatusServiceTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final DeviceBatteryStatusRepository batteryStatusRepository = mock(DeviceBatteryStatusRepository.class);
	private final ApplicationEventPublisher applicationEventPublisher = mock(ApplicationEventPublisher.class);
	private final DeviceBatteryStatusService service = new DeviceBatteryStatusService(deviceRepository,
		batteryStatusRepository, new DomainEventPublisher(applicationEventPublisher));

	private static DeviceBatteryStatus batteryStatus(int id, DeviceBatteryStatusCode code) {
		return DeviceBatteryStatus.reconstitute().id(id).code(code).name(code.name()).sortOrder(id).build();
	}

	private Device deviceWithBatteryStatus(DeviceBatteryStatus batteryStatus) {
		Device device = Device.reconstitute().id(7).batteryStatus(batteryStatus).build();
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);
		return device;
	}

	private List<Object> publishedEvents() {
		ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
		verify(applicationEventPublisher, atLeast(0)).publishEvent(captor.capture());
		return captor.getAllValues();
	}

	@Test
	void listsAllBatteryStatusesAsNamedReferences() {
		when(batteryStatusRepository.findAll()).thenReturn(List.of(
			batteryStatus(1, DeviceBatteryStatusCode.NOT_REPLACED),
			batteryStatus(2, DeviceBatteryStatusCode.REPLACED_DEFECTIVE)));

		assertThat(service.getAllStatus()).containsExactly(
			new NamedIdRef(1, "NOT_REPLACED"), new NamedIdRef(2, "REPLACED_DEFECTIVE"));
	}

	@Test
	void returnsTheBatteryStatusOfTheDevice() {
		when(deviceRepository.getBatteryStatusId(DeviceId.of(7))).thenReturn(1);
		DeviceBatteryStatus batteryStatus = batteryStatus(1, DeviceBatteryStatusCode.NOT_REPLACED);
		when(batteryStatusRepository.getById(1)).thenReturn(batteryStatus);

		assertThat(service.getBatteryStatus(7)).isEqualTo(new NamedIdRef(1, "NOT_REPLACED"));
	}

	@Test
	void returnsNoBatteryStatusWhenNoneIsSet() {
		when(deviceRepository.getBatteryStatusId(DeviceId.of(7))).thenReturn(null);

		assertThat(service.getBatteryStatus(7)).isNull();
	}

	@Test
	void changesTheBatteryStatusSavesTheDeviceAndPublishesTheEvent() {
		Device device = deviceWithBatteryStatus(batteryStatus(1, DeviceBatteryStatusCode.NOT_REPLACED));
		DeviceBatteryStatus defective = batteryStatus(2, DeviceBatteryStatusCode.REPLACED_DEFECTIVE);
		when(batteryStatusRepository.getById(2)).thenReturn(defective);

		service.updateBatteryStatus(7, 2, ACTOR);

		assertThat(device.getBatteryStatus()).isSameAs(defective);
		verify(deviceRepository).save(device);
		assertThat(publishedEvents()).singleElement().isInstanceOf(DeviceBatteryStatusChanged.class);
	}

	@Test
	void doesNothingWhenTheDeviceAlreadyHasTheBatteryStatus() {
		deviceWithBatteryStatus(batteryStatus(1, DeviceBatteryStatusCode.NOT_REPLACED));

		service.updateBatteryStatus(7, 1, ACTOR);

		verify(batteryStatusRepository, never()).getById(any());
		verify(deviceRepository, never()).save(any());
		verifyNoInteractions(applicationEventPublisher);
	}
}