package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 13.10.2026
 */
public interface BusinessPartnerActivityRepository {
	BusinessPartnerActivity getBusinessPartnerActivityById(Integer businessPartnerActivityId);

	List<BusinessPartnerActivity> getBusinessPartnerActivitiesForBusinessPartner(Integer businessPartnerId);

	Integer saveBusinessPartnerActivity(BusinessPartnerActivity activity);
}