package at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects;

import org.junit.jupiter.api.Test;

import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DefectConfirmation.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Fabian Feichter
 * @since 01.01.2027
 */
class DeviceDefectsTests {

	@Test
	void newlyReportedDefectIsNeitherConfirmedNorCorrected() {
		assertThat(DeviceDefects.reported("display")).isEqualTo(new DeviceDefects("display", UNKNOWN, null));
	}

	@Test
	void missingConfirmationIsUnknown() {
		assertThat(new DeviceDefects("display", null, null).getConfirmation()).isEqualTo(UNKNOWN);
	}

	@Test
	void confirmingRemovesTheCorrectedDefect() {
		DeviceDefects defects = new DeviceDefects("display", NOT_CONFIRMED, "water");

		assertThat(defects.confirm()).isEqualTo(new DeviceDefects("display", CONFIRMED, null));
	}

	@Test
	void correctingMeansTheReportedDefectIsNotConfirmed() {
		DeviceDefects defects = new DeviceDefects("display", CONFIRMED, null);

		assertThat(defects.update("display", "water")).isEqualTo(new DeviceDefects("display", NOT_CONFIRMED, "water"));
	}

	@Test
	void removingTheCorrectedDefectConfirmsTheReportedDefect() {
		DeviceDefects defects = new DeviceDefects("display", NOT_CONFIRMED, "water");

		assertThat(defects.update("display", null)).isEqualTo(new DeviceDefects("display", CONFIRMED, null));
		assertThat(defects.update("display", "  ")).isEqualTo(new DeviceDefects("display", CONFIRMED, null));
	}

	@Test
	void changingOnlyTheReportedDefectKeepsConfirmationAndCorrectedDefect() {
		DeviceDefects defects = new DeviceDefects("display", NOT_CONFIRMED, "water");

		assertThat(defects.update("screen", "water")).isEqualTo(new DeviceDefects("screen", NOT_CONFIRMED, "water"));
	}

	@Test
	void updatingWithTheSameValuesChangesNothing() {
		DeviceDefects defects = DeviceDefects.reported("display");

		assertThat(defects.update("display", null)).isEqualTo(defects);
		assertThat(defects.update("display", " ")).isEqualTo(defects);
	}

	@Test
	void reportedDefectIsRequired() {
		DeviceDefects defects = DeviceDefects.reported("display");

		assertThatThrownBy(() -> DeviceDefects.reported(null)).isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> defects.update(null, "water")).isInstanceOf(NullPointerException.class);
	}
}