package at.reparierenstattwegwerfen.backoffice.accounting.internal.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Entity
@Table(name = "accounting_invoice_number")
@Getter
@Setter
public class AccountingInvoiceNumberEntity {

	@Id
	@Column(name = "accounting_invoice_number_id")
	private Integer id;

	@Column(name = "current_invoice_number")
	private Integer currentInvoiceNumber;
}