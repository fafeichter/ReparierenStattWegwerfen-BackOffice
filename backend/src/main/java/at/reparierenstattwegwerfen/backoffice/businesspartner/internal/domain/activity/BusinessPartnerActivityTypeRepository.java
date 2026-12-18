package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface BusinessPartnerActivityTypeRepository {

	BusinessPartnerActivityType getById(Integer activityTypeId);

	BusinessPartnerActivityType getByCode(BusinessPartnerActivityTypeCode code);
}