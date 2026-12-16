package at.reparierenstattwegwerfen.backoffice.accounting.internal.infrastructure.persistence.repository;

import at.reparierenstattwegwerfen.backoffice.accounting.internal.infrastructure.persistence.entity.AccountingInvoiceNumberEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 13.10.2026
 */
public interface SpringDataAccountingInvoiceNumberRepository extends JpaRepository<AccountingInvoiceNumberEntity, Integer> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("from AccountingInvoiceNumberEntity")
	List<AccountingInvoiceNumberEntity> findAllForUpdate();
}