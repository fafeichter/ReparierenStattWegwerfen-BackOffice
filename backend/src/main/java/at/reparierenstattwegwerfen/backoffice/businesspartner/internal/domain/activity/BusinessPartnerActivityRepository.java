package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 13.10.2026
 */
public interface BusinessPartnerActivityRepository {
	BusinessPartnerActivity getById(Integer businessPartnerActivityId);

	List<BusinessPartnerActivity> getByBusinessPartnerIdWithRelations(Integer businessPartnerId);

	Integer save(BusinessPartnerActivity activity);
}