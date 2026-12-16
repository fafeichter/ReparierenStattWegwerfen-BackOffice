package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity;

/**
 * @author Fabian Feichter
 * @since 16.12.2026
 */
public enum BusinessPartnerActivityTypeCode {

	CREATED,
	NAME_CHANGED,
	ADDRESS_CHANGED,
	ASSIGNED_AS_SELLER,
	ASSIGNED_AS_BUYER,
	MARKED_AS_SCAMMER,
	UNMARKED_AS_SCAMMER,
	REMOVED_AS_BUYER;
}