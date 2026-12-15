package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.activity;

import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface BusinessPartnerActivityUseCase {

	List<BusinessPartnerActivityView> getActivitiesForBusinessPartner(Integer businessPartnerId);

	BusinessPartnerActivityView getActivity(Integer businessPartnerActivityId);
}