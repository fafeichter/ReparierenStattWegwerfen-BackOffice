package at.reparierenstattwegwerfen.backoffice.device.internal.application.status;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceInRepair;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusRepository;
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
class DeviceStatusServiceTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final DeviceStatusRepository statusRepository = mock(DeviceStatusRepository.class);
	private final ApplicationEventPublisher applicationEventPublisher = mock(ApplicationEventPublisher.class);
	private final DeviceStatusService service = new DeviceStatusService(deviceRepository, statusRepository,
		new DomainEventPublisher(applicationEventPublisher));

	private static DeviceStatus status(int id, DeviceStatusCode code) {
		return DeviceStatus.reconstitute().id(id).code(code).name(code.name()).build();
	}

	private Device deviceWithStatus(DeviceStatus status) {
		Device device = Device.reconstitute().id(7).status(status).build();
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);
		return device;
	}

	private List<Object> publishedEvents() {
		ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
		verify(applicationEventPublisher, atLeast(0)).publishEvent(captor.capture());
		return captor.getAllValues();
	}

	@Test
	void listsTheNonSystemStatusesAsNamedReferences() {
		when(statusRepository.findAllNonSystem()).thenReturn(List.of(
			status(1, DeviceStatusCode.CREATED), status(2, DeviceStatusCode.ARRIVED)));

		assertThat(service.getAllNonSystemStatus()).containsExactly(
			new NamedIdRef(1, "CREATED"), new NamedIdRef(2, "ARRIVED"));
	}

	@Test
	void returnsTheStatusOfTheDevice() {
		when(deviceRepository.getStatusId(DeviceId.of(7))).thenReturn(3);
		DeviceStatus status = status(3, DeviceStatusCode.IN_REPAIR);
		when(statusRepository.getById(3)).thenReturn(status);

		assertThat(service.getStatus(7)).isEqualTo(new NamedIdRef(3, "IN_REPAIR"));
	}

	@Test
	void changesTheStatusSavesTheDeviceAndPublishesTheStatusEvent() {
		Device device = deviceWithStatus(status(1, DeviceStatusCode.CREATED));
		DeviceStatus inRepair = status(3, DeviceStatusCode.IN_REPAIR);
		when(statusRepository.getById(3)).thenReturn(inRepair);

		service.updateStatusOfDevice(7, 3, ACTOR);

		assertThat(device.getStatus()).isSameAs(inRepair);
		verify(deviceRepository).save(device);
		assertThat(publishedEvents()).singleElement().isInstanceOf(DeviceInRepair.class);
	}

	@Test
	void doesNothingWhenTheDeviceAlreadyHasTheStatus() {
		deviceWithStatus(status(1, DeviceStatusCode.CREATED));

		service.updateStatusOfDevice(7, 1, ACTOR);

		verify(statusRepository, never()).getById(any());
		verify(deviceRepository, never()).save(any());
		verifyNoInteractions(applicationEventPublisher);
	}
}