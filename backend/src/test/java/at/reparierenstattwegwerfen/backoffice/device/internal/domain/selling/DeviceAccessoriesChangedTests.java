package at.reparierenstattwegwerfen.backoffice.device.internal.domain.selling;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class DeviceAccessoriesChangedTests {

	private static DeviceAccessoriesChanged event(Boolean charger, Boolean cable, Boolean packaging) {
		return DeviceAccessoriesChanged.builder()
			.actor(Actor.of("tester"))
			.deviceId(1)
			.charger(charger)
			.chargingCable(cable)
			.originalPackaging(packaging)
			.build();
	}

	@Test
	void formatsPresentAccessoriesAsYes() {
		assertThat(event(true, true, true).getNameFormatted())
			.isEqualTo("Ladegerät: Ja, Ladekabel: Ja, OVP: Ja");
	}

	@Test
	void formatsMissingAndUnknownAccessoriesAsNo() {
		assertThat(event(false, null, true).getNameFormatted())
			.isEqualTo("Ladegerät: Nein, Ladekabel: Nein, OVP: Ja");
	}
}