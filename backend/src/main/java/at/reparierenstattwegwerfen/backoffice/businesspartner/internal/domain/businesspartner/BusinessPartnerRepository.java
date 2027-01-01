package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageQuery;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.PageResult;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface BusinessPartnerRepository {

	BusinessPartner getById(BusinessPartnerId businessPartnerId);

	BusinessPartner getByIdWithAddress(BusinessPartnerId businessPartnerId);

	BusinessPartnerAddress getAddress(BusinessPartnerId businessPartnerId);

	BusinessPartner save(BusinessPartner businessPartner);

	PageResult<BusinessPartner> search(PageQuery query);
}