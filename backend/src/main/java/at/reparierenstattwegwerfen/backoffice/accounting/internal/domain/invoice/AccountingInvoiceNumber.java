package at.reparierenstattwegwerfen.backoffice.accounting.internal.domain.invoice;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Getter
@Builder(builderMethodName = "reconstitute")
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AccountingInvoiceNumber {

	private final Integer id;
	private final Integer currentInvoiceNumber;

	public AccountingInvoiceNumber nextInvoiceNumber() {
		return new AccountingInvoiceNumber(id, currentInvoiceNumber + 1);
	}
}