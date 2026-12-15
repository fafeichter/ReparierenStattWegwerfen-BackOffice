package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.activity;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class BusinessPartnerActivityView {
	Integer businessPartnerActivityId;
	Integer businessPartnerId;
	String action;
	String value;
	String actor;
	LocalDateTime date;
}