package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.partner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner.BusinessPartnerRepository;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Service
@RequiredArgsConstructor
public class BusinessPartnerSearchService implements BusinessPartnerSearchUseCase {

	private final BusinessPartnerRepository businessPartnerRepository;
	private final BusinessPartnerDetailsMapper detailsMapper;

	@Transactional(readOnly = true)
	@Override
	public PageResult<BusinessPartnerSummary> search(PageQuery query) {
		return businessPartnerRepository.search(query)
			.map(detailsMapper::toSummary);
	}
}