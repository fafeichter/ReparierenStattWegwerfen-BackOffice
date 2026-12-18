package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountry;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class BusinessPartnerAddressTests {

	@Test
	void nameContainsAllParts() {
		BusinessPartnerAddress address = BusinessPartnerAddress.create(
			" Hauptstrasse ", "1", "1010", "Wien",
			BusinessPartnerAddressCountry.builder().name("Austria").build());

		assertThat(address.getName()).isEqualTo("Hauptstrasse 1, 1010 Wien, Austria");
	}

	@Test
	void missingPartsAreReplacedByDash() {
		BusinessPartnerAddress address = BusinessPartnerAddress.create(null, " ", null, "", null);

		assertThat(address.getName()).isEqualTo("- -, - -, -");
	}

	@Test
	void nameChangedEventFormatsName() {
		BusinessPartnerNameChanged event = BusinessPartnerNameChanged.builder()
			.firstName(" Max ")
			.lastName(null)
			.build();

		assertThat(event.getNameFormatted()).isEqualTo("Max -");
	}
}