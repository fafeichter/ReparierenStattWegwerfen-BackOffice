package at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects;

import org.junit.jupiter.api.Test;

import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DefectConfirmation.*;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class DefectConfirmationTests {

	@Test
	void fromBooleanMapsNullTrueAndFalse() {
		assertThat(DefectConfirmation.fromBoolean(null)).isEqualTo(UNKNOWN);
		assertThat(DefectConfirmation.fromBoolean(true)).isEqualTo(CONFIRMED);
		assertThat(DefectConfirmation.fromBoolean(false)).isEqualTo(NOT_CONFIRMED);
	}

	@Test
	void toBooleanIsTheInverseOfFromBoolean() {
		assertThat(UNKNOWN.toBoolean()).isNull();
		assertThat(CONFIRMED.toBoolean()).isTrue();
		assertThat(NOT_CONFIRMED.toBoolean()).isFalse();
	}

	@Test
	void onlyNotConfirmedIsNeitherConfirmedNorUnknown() {
		assertThat(UNKNOWN.isConfirmedOrUnknown()).isTrue();
		assertThat(CONFIRMED.isConfirmedOrUnknown()).isTrue();
		assertThat(NOT_CONFIRMED.isConfirmedOrUnknown()).isFalse();
	}
}