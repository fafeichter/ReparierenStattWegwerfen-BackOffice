package at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class DeviceTagAssignmentTests {

	private static final Actor ACTOR = Actor.of("tester");

	@Test
	void assignCreatesUnsavedAssignmentForDeviceAndTag() {
		DeviceTagAssignment assignment = DeviceTagAssignment.assign(new DeviceId(7), 5, ACTOR);

		assertThat(assignment.getId()).isNull();
		assertThat(assignment.getDeviceId()).isEqualTo(new DeviceId(7));
		assertThat(assignment.getTagId()).isEqualTo(5);
	}

	@Test
	void assignRecordsTagAddedEvent() {
		DeviceTagAssignment assignment = DeviceTagAssignment.assign(new DeviceId(7), 5, ACTOR);

		assertThat(assignment.pullDomainEvents())
			.singleElement()
			.isInstanceOfSatisfying(DeviceTagAdded.class, event -> {
				assertThat(event.getDeviceId()).isEqualTo(7);
				assertThat(event.getNewDeviceTagId()).isEqualTo(5);
				assertThat(event.getActor()).isSameAs(ACTOR);
			});
	}

	@Test
	void reconstitutedAssignmentRecordsNoEvents() {
		DeviceTagAssignment assignment = DeviceTagAssignment.reconstitute().id(1).deviceId(new DeviceId(7)).tagId(5).build();

		assertThat(assignment.pullDomainEvents()).isEmpty();
	}
}