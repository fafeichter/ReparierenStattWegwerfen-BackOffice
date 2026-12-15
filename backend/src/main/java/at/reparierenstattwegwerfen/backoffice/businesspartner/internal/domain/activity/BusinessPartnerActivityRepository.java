package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface BusinessPartnerActivityRepository {

	BusinessPartnerActivity getById(Integer activityId);

	List<BusinessPartnerActivity> getAllByBusinessPartnerId(Integer businessPartnerId);

	BusinessPartnerActivity save(BusinessPartnerActivity activity);
}