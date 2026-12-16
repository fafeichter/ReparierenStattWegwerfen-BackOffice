package at.reparierenstattwegwerfen.backoffice.device.internal.application.activity;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivity;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityCreated;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityType;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityTypeCode;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityTypeRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.DeviceSerialNumberChanged;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class DeviceActivityRecordingServiceTests {

	private final DeviceActivityRepository activityRepository = mock(DeviceActivityRepository.class);
	private final DeviceActivityTypeRepository activityTypeRepository = mock(DeviceActivityTypeRepository.class);
	private final DeviceActivityDescriber describer = new DeviceActivityDescriber(null, null, null, null, null, null,
		null, null, null, null, null, null);
	private final ApplicationEventPublisher events = mock(ApplicationEventPublisher.class);

	private final DeviceActivityRecordingService service = new DeviceActivityRecordingService(activityRepository,
		activityTypeRepository, describer, events);

	@Test
	void savesActivityAndPublishesCreatedEvent() {
		DeviceActivityType type = DeviceActivityType.reconstitute()
			.id(11).code(DeviceActivityTypeCode.SERIAL_NUMBER_CHANGED).name("Seriennummer").build();
		when(activityTypeRepository.getByCode(DeviceActivityTypeCode.SERIAL_NUMBER_CHANGED)).thenReturn(type);
		when(activityRepository.save(any(DeviceActivity.class))).thenReturn(99);
		DeviceSerialNumberChanged event = DeviceSerialNumberChanged.builder()
			.actor(Actor.of("tester")).deviceId(5).serialNumber("ABC123").build();

		service.on(event);

		ArgumentCaptor<DeviceActivity> activity = ArgumentCaptor.forClass(DeviceActivity.class);
		verify(activityRepository).save(activity.capture());
		assertThat(activity.getValue().getName()).isEqualTo("ABC123");
		assertThat(activity.getValue().getActor()).isEqualTo("tester");
		assertThat(activity.getValue().getDeviceId()).isEqualTo(5);
		assertThat(activity.getValue().getActivityType()).isSameAs(type);
		assertThat(activity.getValue().getDate()).isEqualTo(event.getOccurredAt());

		ArgumentCaptor<DeviceActivityCreated> published = ArgumentCaptor.forClass(DeviceActivityCreated.class);
		verify(events).publishEvent(published.capture());
		assertThat(published.getValue().getDeviceActivityId()).isEqualTo(99);
	}
}