package at.reparierenstattwegwerfen.backoffice.device.internal.application.activity;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivity;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityType;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity.DeviceActivityTypeCode;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class DeviceActivityQueryServiceTests {

	private static final LocalDateTime DATE = LocalDateTime.of(2026, 12, 1, 8, 15);

	private final DeviceActivityRepository activityRepository = mock(DeviceActivityRepository.class);
	private final DeviceActivityQueryService service = new DeviceActivityQueryService(activityRepository);

	private static DeviceActivity activity(int id) {
		return DeviceActivity.reconstitute()
			.id(id)
			.name("Status changed to sold")
			.actor("tester")
			.deviceId(DeviceId.of(7))
			.activityType(DeviceActivityType.reconstitute()
				.id(2)
				.code(DeviceActivityTypeCode.STATUS_CHANGED)
				.name("Status changed")
				.build())
			.date(DATE)
			.build();
	}

	private static DeviceActivitySummary summary(int id) {
		return DeviceActivitySummary.builder()
			.deviceActivityId(id)
			.deviceId(7)
			.action("Status changed")
			.value("Status changed to sold")
			.actor("tester")
			.date(DATE)
			.build();
	}

	private static DeviceLastActivitySummary lastSummary() {
		return DeviceLastActivitySummary.builder().deviceId(7).action("Status changed").actor("tester").date(DATE).build();
	}

	@Test
	void listsTheActivitiesOfADevice() {
		when(activityRepository.findByDevice(DeviceId.of(7))).thenReturn(List.of(activity(1), activity(2)));

		assertThat(service.getActivitiesForDevice(7)).containsExactly(summary(1), summary(2));
	}

	@Test
	void returnsASingleActivity() {
		when(activityRepository.getById(3)).thenReturn(activity(3));

		assertThat(service.getActivity(3)).isEqualTo(summary(3));
	}

	@Test
	void listsTheLatestActivities() {
		PageQuery page = new PageQuery(0, 10, List.of());
		when(activityRepository.findLatest(page)).thenReturn(List.of(activity(1)));

		assertThat(service.getLastActivities(page)).containsExactly(lastSummary());
	}

	@Test
	void returnsASingleLastActivity() {
		when(activityRepository.getById(3)).thenReturn(activity(3));

		assertThat(service.getLastActivity(3)).isEqualTo(lastSummary());
	}
}