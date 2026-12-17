package at.reparierenstattwegwerfen.backoffice.accounting.internal.application;

import at.reparierenstattwegwerfen.backoffice.accounting.internal.domain.invoice.AccountingInvoiceNumber;
import at.reparierenstattwegwerfen.backoffice.accounting.internal.domain.invoice.AccountingInvoiceNumberRepository;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
class AccountingInvoiceServiceTests {

	@Test
	void requestNextInvoiceNumberPersistsAndReturnsIncrementedNumber() {
		InMemoryNumbers numbers = new InMemoryNumbers();
		AccountingInvoiceService service = new AccountingInvoiceService(numbers);

		assertThat(service.requestNextInvoiceNumber()).isEqualTo(11);
		assertThat(service.requestNextInvoiceNumber()).isEqualTo(12);
		assertThat(numbers.getCurrent().getCurrentInvoiceNumber()).isEqualTo(12);
	}

	private static final class InMemoryNumbers implements AccountingInvoiceNumberRepository {

		private AccountingInvoiceNumber stored = AccountingInvoiceNumber.reconstitute().id(1).currentInvoiceNumber(10).build();

		@Override
		public AccountingInvoiceNumber getCurrent() {
			return stored;
		}

		@Override
		public void save(AccountingInvoiceNumber number) {
			stored = number;
		}
	}
}