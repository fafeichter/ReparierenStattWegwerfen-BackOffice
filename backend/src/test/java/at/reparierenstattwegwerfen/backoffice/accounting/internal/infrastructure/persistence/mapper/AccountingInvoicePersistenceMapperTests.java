package at.reparierenstattwegwerfen.backoffice.accounting.internal.infrastructure.persistence.mapper;

import at.reparierenstattwegwerfen.backoffice.accounting.internal.domain.invoice.AccountingInvoice;
import at.reparierenstattwegwerfen.backoffice.accounting.internal.infrastructure.persistence.entity.AccountingInvoiceEntity;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 21.12.2026
 */
class AccountingInvoicePersistenceMapperTests {

	private final AccountingInvoicePersistenceMapper mapper = new AccountingInvoicePersistenceMapperImpl();

	@Test
	void roundTripKeepsEveryColumn() {
		AccountingInvoiceEntity entity = new AccountingInvoiceEntity();
		entity.setId(1);
		entity.setNumber(2026001);
		entity.setDate(LocalDate.of(2026, 12, 5));

		AccountingInvoice invoice = mapper.toDomain(entity);

		assertThat(invoice.getNumber()).isEqualTo(2026001);
		assertThat(invoice.getDate()).isEqualTo(LocalDate.of(2026, 12, 5));
		assertThat(mapper.toEntity(invoice)).usingRecursiveComparison().ignoringFieldsMatchingRegexes("\\$\\$_hibernate_.*").isEqualTo(entity);
	}

	@Test
	void nullsAreMappedToNull() {
		assertThat(mapper.toDomain(null)).isNull();
		assertThat(mapper.toEntity(null)).isNull();
	}
}