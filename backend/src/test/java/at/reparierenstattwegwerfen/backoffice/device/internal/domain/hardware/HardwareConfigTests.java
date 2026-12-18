package at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class HardwareConfigTests {

	@Test
	void noHardwareConfigHasNoParts() {
		HardwareConfig none = HardwareConfig.none();

		assertThat(none.getAppleSiliconId()).isNull();
		assertThat(none.getAppleSiliconUnifiedMemoryId()).isNull();
		assertThat(none.getStorageId()).isNull();
		assertThat(none.getColorId()).isNull();
	}

	@Test
	void hardwareConfigsAreComparedByValue() {
		assertThat(new HardwareConfig(1, 2, 3, 4)).isEqualTo(new HardwareConfig(1, 2, 3, 4));
		assertThat(new HardwareConfig(1, 2, 3, 4)).isNotEqualTo(new HardwareConfig(1, 2, 3, 5));
		assertThat(HardwareConfig.none()).isEqualTo(new HardwareConfig(null, null, null, null));
	}
}