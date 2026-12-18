package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class DisplayValueTests {

	@Test
	void missingOrBlankValuesBecomeADash() {
		assertThat(DisplayValue.orDash(null)).isEqualTo("-");
		assertThat(DisplayValue.orDash("")).isEqualTo("-");
		assertThat(DisplayValue.orDash("   ")).isEqualTo("-");
	}

	@Test
	void presentValuesAreTrimmed() {
		assertThat(DisplayValue.orDash("  Wien ")).isEqualTo("Wien");
	}
}