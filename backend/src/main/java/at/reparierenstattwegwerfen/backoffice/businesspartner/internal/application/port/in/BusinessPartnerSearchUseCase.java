package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface BusinessPartnerSearchUseCase {

	Page<BusinessPartnerSummary> search(Pageable page);
}