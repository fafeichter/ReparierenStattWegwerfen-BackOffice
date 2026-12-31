package at.reparierenstattwegwerfen.backoffice.device.internal.application.tags;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.Device;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.DeviceRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.*;
import at.reparierenstattwegwerfen.backoffice.model.ModelApi;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.ModelId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import at.reparierenstattwegwerfen.backoffice.springsupport.DomainEventPublisher;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceTagsServiceTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
	private final DeviceTagRepository tagRepository = mock(DeviceTagRepository.class);
	private final DeviceTagAssignmentRepository assignmentRepository = mock(DeviceTagAssignmentRepository.class);
	private final ApplicationEventPublisher applicationEventPublisher = mock(ApplicationEventPublisher.class);
	private final ModelApi modelApi = mock(ModelApi.class);
	private final DeviceTagsService service = new DeviceTagsService(deviceRepository, tagRepository,
		assignmentRepository, new DomainEventPublisher(applicationEventPublisher), modelApi);

	private static DeviceTag tag(int id, String name) {
		return DeviceTag.reconstitute().id(id).name(name).sortOrder(id).build();
	}

	private List<Object> publishedEvents() {
		ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
		verify(applicationEventPublisher, atLeast(0)).publishEvent(captor.capture());
		return captor.getAllValues();
	}

	@Test
	void assignsTheTagToTheDeviceAndPublishesTheEvent() {
		when(deviceRepository.getById(DeviceId.of(7))).thenReturn(Device.reconstitute().id(7).build());
		when(tagRepository.getById(3)).thenReturn(tag(3, "Fragile"));

		service.addTagToDevice(7, 3, ACTOR);

		ArgumentCaptor<DeviceTagAssignment> saved = ArgumentCaptor.forClass(DeviceTagAssignment.class);
		verify(assignmentRepository).save(saved.capture());
		assertThat(saved.getValue().getDeviceId()).isEqualTo(DeviceId.of(7));
		assertThat(saved.getValue().getTagId()).isEqualTo(3);
		assertThat(publishedEvents()).singleElement().isInstanceOf(DeviceTagAdded.class);
	}

	@Test
	void removesTheTagFromTheDeviceAndPublishesTheEvent() {
		service.removeTagFromDevice(7, 3, ACTOR);

		verify(assignmentRepository).deleteByDeviceIdAndTagId(DeviceId.of(7), 3);
		assertThat(publishedEvents()).singleElement().isInstanceOf(DeviceTagRemoved.class);
	}

	@Test
	void returnsASingleTag() {
		when(tagRepository.getById(3)).thenReturn(tag(3, "Fragile"));

		assertThat(service.getTag(3)).isEqualTo(new NamedIdRef(3, "Fragile"));
	}

	@Test
	void listsTheTagsThatFitTheModelSeriesAndAreNotYetAssigned() {
		when(deviceRepository.getById(DeviceId.of(7)))
			.thenReturn(Device.reconstitute().id(7).modelId(ModelId.of(2)).build());
		when(modelApi.getModelSeries(ModelId.of(2))).thenReturn(new NamedIdRef(9, "MacBook Pro"));
		when(tagRepository.findAllRemainingForDevice(DeviceId.of(7), 9))
			.thenReturn(List.of(tag(3, "Fragile"), tag(4, "Gift")));

		assertThat(service.getRemainingTagsForDevice(7)).containsExactly(
			new NamedIdRef(3, "Fragile"), new NamedIdRef(4, "Gift"));
	}
}