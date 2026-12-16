package at.reparierenstattwegwerfen.backoffice.accounting.internal.domain.invoice;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class AccountingInvoiceNumberTests {

	@Test
	void nextInvoiceNumberIncrementsAndKeepsIdentity() {
		AccountingInvoiceNumber current = AccountingInvoiceNumber.reconstitute().id(1).currentInvoiceNumber(41).build();

		AccountingInvoiceNumber next = current.nextInvoiceNumber();

		assertThat(next.getId()).isEqualTo(1);
		assertThat(next.getCurrentInvoiceNumber()).isEqualTo(42);
		assertThat(current.getCurrentInvoiceNumber()).isEqualTo(41);
	}
}