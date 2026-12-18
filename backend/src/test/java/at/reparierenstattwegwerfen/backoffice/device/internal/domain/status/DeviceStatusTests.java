package at.reparierenstattwegwerfen.backoffice.device.internal.domain.status;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusCode.*;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class DeviceStatusTests {

	@Test
	void onlyArrivedInRepairAndRepairedStatusCodesAreToFinish() {
		assertThat(Arrays.stream(DeviceStatusCode.values()).filter(DeviceStatusCode::isToFinish))
			.containsExactlyInAnyOrder(ARRIVED, IN_REPAIR, REPAIRED);
	}

	@Test
	void statusIsToFinishWhenItsCodeIs() {
		assertThat(DeviceStatus.reconstitute().code(IN_REPAIR).build().isToFinish()).isTrue();
		assertThat(DeviceStatus.reconstitute().code(SOLD).build().isToFinish()).isFalse();
	}

	@Test
	void statusWithoutCodeIsNotToFinish() {
		assertThat(DeviceStatus.reconstitute().build().isToFinish()).isFalse();
	}
}