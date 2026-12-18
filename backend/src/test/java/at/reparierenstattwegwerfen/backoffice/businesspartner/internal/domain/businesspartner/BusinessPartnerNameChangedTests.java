package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 17.12.2026
 */
class BusinessPartnerNameChangedTests {

	private static BusinessPartnerNameChanged event(String firstName, String lastName) {
		return BusinessPartnerNameChanged.builder()
			.actor(Actor.of("tester"))
			.businessPartnerId(1)
			.firstName(firstName)
			.lastName(lastName)
			.build();
	}

	@Test
	void formatsFirstAndLastName() {
		assertThat(event("Max", "Mustermann").getNameFormatted()).isEqualTo("Max Mustermann");
	}

	@Test
	void replacesMissingPartsByDash() {
		assertThat(event(null, " ").getNameFormatted()).isEqualTo("- -");
	}
}