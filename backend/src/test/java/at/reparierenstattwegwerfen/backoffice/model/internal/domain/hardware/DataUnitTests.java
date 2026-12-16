package at.reparierenstattwegwerfen.backoffice.model.internal.domain.hardware;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class DataUnitTests {

	@Test
	void suffixRoundTrips() {
		for (DataUnit unit : DataUnit.values()) {
			assertThat(DataUnit.fromSuffix(unit.getSuffix())).isEqualTo(unit);
		}
	}

	@Test
	void unknownSuffixIsRejected() {
		assertThatThrownBy(() -> DataUnit.fromSuffix("XB")).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void describeKeepsGigabyteAndTerabyteLabels() {
		assertThat(DataUnit.describe((short) 16, DataUnit.GIGABYTES)).isEqualTo("16 GB");
		assertThat(DataUnit.describe((short) 2, DataUnit.TERABYTES)).isEqualTo("2 TB");
	}
}