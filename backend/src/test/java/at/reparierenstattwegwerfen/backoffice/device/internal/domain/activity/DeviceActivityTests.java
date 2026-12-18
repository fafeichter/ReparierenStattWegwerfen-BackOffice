package at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityTypeCode.STATUS_CHANGED;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class DeviceActivityTests {

	@Test
	void recordCreatesUnsavedActivityForTheActorsUsername() {
		DeviceActivityType type = DeviceActivityType.reconstitute().id(2).name("Status").code(STATUS_CHANGED).build();
		LocalDateTime occurredAt = LocalDateTime.of(2026, 5, 6, 7, 8);

		DeviceActivity activity = DeviceActivity.record(new DeviceId(7), Actor.of("tester"), occurredAt, type, "Sold");

		assertThat(activity.getId()).isNull();
		assertThat(activity.getDeviceId()).isEqualTo(new DeviceId(7));
		assertThat(activity.getActor()).isEqualTo("tester");
		assertThat(activity.getDate()).isEqualTo(occurredAt);
		assertThat(activity.getActivityType()).isSameAs(type);
		assertThat(activity.getName()).isEqualTo("Sold");
	}
}