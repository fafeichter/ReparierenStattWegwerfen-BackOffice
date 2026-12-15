package at.reparierenstattwegwerfen.backoffice.accounting.internal.application;

import at.reparierenstattwegwerfen.backoffice.accounting.AccountingInvoiceService;
import at.reparierenstattwegwerfen.backoffice.accounting.internal.domain.invoice.AccountingInvoiceNumber;
import at.reparierenstattwegwerfen.backoffice.accounting.internal.domain.invoice.AccountingInvoiceNumberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Fabian Feichter
 * @since 28.10.2026
 */
@Service
@RequiredArgsConstructor
public class AccountingInvoiceServiceImpl implements AccountingInvoiceService {

	private final AccountingInvoiceNumberRepository accountingInvoiceNumberRepository;

	@Transactional
	@Override
	public synchronized Integer requestNextInvoiceNumber() {
		AccountingInvoiceNumber currentNumberInvoiceNumber = accountingInvoiceNumberRepository
			.getCurrentAccountingInvoiceNumber();
		AccountingInvoiceNumber nextInvoiceNumber = currentNumberInvoiceNumber.nextInvoiceNumber();
		accountingInvoiceNumberRepository.save(nextInvoiceNumber);

		return nextInvoiceNumber.getCurrentInvoiceNumber();
	}
}