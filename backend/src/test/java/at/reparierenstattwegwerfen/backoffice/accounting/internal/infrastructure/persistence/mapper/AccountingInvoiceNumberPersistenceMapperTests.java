package at.reparierenstattwegwerfen.backoffice.accounting.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.accounting.internal.domain.invoice.AccountingInvoiceNumber;
import at.reparierenstattwegwerfen.backoffice.accounting.internal.infrastructure.persistence.entity.AccountingInvoiceNumberEntity;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class AccountingInvoiceNumberPersistenceMapperTests {

	private final AccountingInvoiceNumberPersistenceMapper mapper = new AccountingInvoiceNumberPersistenceMapperImpl();

	@Test
	void roundTripKeepsEveryColumn() {
		AccountingInvoiceNumberEntity entity = new AccountingInvoiceNumberEntity();
		entity.setId(1);
		entity.setCurrentInvoiceNumber(2026010);

		AccountingInvoiceNumber invoiceNumber = mapper.toDomain(entity);

		assertThat(invoiceNumber.getCurrentInvoiceNumber()).isEqualTo(2026010);
		assertThat(mapper.toEntity(invoiceNumber)).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(entity);
	}

	@Test
	void nullsAreMappedToNull() {
		assertThat(mapper.toDomain(null)).isNull();
		assertThat(mapper.toEntity(null)).isNull();
	}
}