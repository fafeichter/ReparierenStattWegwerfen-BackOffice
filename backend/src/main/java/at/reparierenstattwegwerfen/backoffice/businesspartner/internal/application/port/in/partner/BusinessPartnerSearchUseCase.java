package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.partner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageResult;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface BusinessPartnerSearchUseCase {

	PageResult<BusinessPartnerSummary> search(PageQuery query);
}