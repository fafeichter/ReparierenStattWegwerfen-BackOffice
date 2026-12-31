package at.reparierenstattwegwerfen.backoffice.device.internal.application.grade;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGrade;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeRepository;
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
class DeviceGradeServiceTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final DeviceGradeRepository gradeRepository = mock(DeviceGradeRepository.class);
	private final ApplicationEventPublisher applicationEventPublisher = mock(ApplicationEventPublisher.class);
	private final DeviceGradeService service = new DeviceGradeService(gradeRepository, deviceRepository,
		new DomainEventPublisher(applicationEventPublisher));

	private static DeviceGrade grade(int id, String tier) {
		return DeviceGrade.reconstitute().id(id).tier(tier).description("Grade " + tier).sortOrder(id).build();
	}

	private Device deviceWithGrade(DeviceGrade grade) {
		Device device = Device.reconstitute().id(7).grade(grade).build();
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(device);
		return device;
	}

	private List<Object> publishedEvents() {
		ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
		verify(applicationEventPublisher, atLeast(0)).publishEvent(captor.capture());
		return captor.getAllValues();
	}

	@Test
	void listsAllGradesWithIdAndName() {
		DeviceGrade gradeA = grade(1, "A");
		DeviceGrade gradeB = grade(2, "B");
		when(gradeRepository.findAll()).thenReturn(List.of(gradeA, gradeB));

		assertThat(service.getAllGrades()).containsExactly(
			DeviceGradeSummary.builder().id(1).name(gradeA.getName()).build(),
			DeviceGradeSummary.builder().id(2).name(gradeB.getName()).build());
	}

	@Test
	void returnsTheGradeOfTheDevice() {
		when(deviceRepository.getGradeId(DeviceId.of(7))).thenReturn(1);
		DeviceGrade grade = grade(1, "A");
		when(gradeRepository.getById(1)).thenReturn(grade);

		assertThat(service.getGrade(7)).isEqualTo(new NamedIdRef(1, "A - Grade A"));
	}

	@Test
	void returnsNoGradeWhenNoneIsSet() {
		when(deviceRepository.getGradeId(DeviceId.of(7))).thenReturn(null);

		assertThat(service.getGrade(7)).isNull();
	}

	@Test
	void changesTheGradeSavesTheDeviceAndPublishesTheGradeEvent() {
		Device device = deviceWithGrade(grade(1, "A"));
		DeviceGrade gradeB = grade(2, "B");
		when(gradeRepository.getById(2)).thenReturn(gradeB);

		service.updateGrade(7, 2, ACTOR);

		assertThat(device.getGrade()).isSameAs(gradeB);
		verify(deviceRepository).save(device);
		assertThat(publishedEvents()).singleElement().isInstanceOf(DeviceGradeChanged.class);
	}

	@Test
	void doesNothingWhenTheDeviceAlreadyHasTheGrade() {
		deviceWithGrade(grade(1, "A"));

		service.updateGrade(7, 1, ACTOR);

		verify(gradeRepository, never()).getById(any());
		verify(deviceRepository, never()).save(any());
		verifyNoInteractions(applicationEventPublisher);
	}
}