package at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainValidationException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Fabian Feichter
 * @since 16.12.2026
 */
class BatteryHealthTests {

	@Test
	void acceptsBoundaryValuesAndNulls() {
		assertThat(new BatteryHealth(0, 0).getMaximumCapacity()).isZero();
		assertThat(new BatteryHealth(100, 1500).getCycleCount()).isEqualTo(1500);
		assertThat(new BatteryHealth(null, null).determineStatusCode()).isNull();
	}

	@Test
	void rejectsCapacityOutsideZeroToHundred() {
		assertThatThrownBy(() -> new BatteryHealth(-1, 10)).isInstanceOf(DomainValidationException.class);
		assertThatThrownBy(() -> new BatteryHealth(101, 10)).isInstanceOf(DomainValidationException.class);
	}

	@Test
	void rejectsNegativeCycleCount() {
		assertThatThrownBy(() -> new BatteryHealth(90, -1)).isInstanceOf(DomainValidationException.class);
	}

	@Test
	void derivesStatusCodeFromCapacityAndCycles() {
		assertThat(new BatteryHealth(79, 100).determineStatusCode())
			.isEqualTo(DeviceBatteryStatusCode.REPLACED_SERVICE_RECOMMENDED);
		assertThat(new BatteryHealth(90, 1001).determineStatusCode())
			.isEqualTo(DeviceBatteryStatusCode.REPLACED_SERVICE_RECOMMENDED);
		assertThat(new BatteryHealth(90, 100).determineStatusCode()).isEqualTo(DeviceBatteryStatusCode.NOT_REPLACED);
		assertThat(new BatteryHealth(82, null).determineStatusCode())
			.isEqualTo(DeviceBatteryStatusCode.REPLACED_VOLUNTARILY);
	}

	@Test
	void hasNoStatusCodeWhenTheDataDoesNotDecideIt() {
		assertThat(new BatteryHealth(null, 100).determineStatusCode()).isNull();
		assertThat(new BatteryHealth(95, null).determineStatusCode()).isNull();
	}
}