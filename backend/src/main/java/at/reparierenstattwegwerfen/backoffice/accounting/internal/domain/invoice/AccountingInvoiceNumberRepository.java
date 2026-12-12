package at.reparierenstattwegwerfen.backoffice.accounting.internal.domain.invoice;

/**
 * @author Fabian Feichter
 * @since 13.10.2026
 */
public interface AccountingInvoiceNumberRepository {

	AccountingInvoiceNumber getCurrentAccountingInvoiceNumber();

	void save(AccountingInvoiceNumber number);
}