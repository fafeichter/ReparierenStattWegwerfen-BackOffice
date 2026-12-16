package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.activity;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface BusinessPartnerActivityUseCase {

	List<BusinessPartnerActivityDetails> getActivitiesForBusinessPartner(Integer businessPartnerId);

	BusinessPartnerActivityDetails getActivity(Integer businessPartnerActivityId);
}