package at.reparierenstattwegwerfen.backoffice.accounting.internal.domain.invoice;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Getter
@Builder(builderMethodName = "reconstitute")
public class AccountingInvoice {

	private final Integer id;
	private final Integer number;
	private final LocalDate date;
}