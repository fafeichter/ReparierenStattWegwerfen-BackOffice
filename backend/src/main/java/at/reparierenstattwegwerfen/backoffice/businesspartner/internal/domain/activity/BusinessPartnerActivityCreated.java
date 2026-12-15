package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainEvent;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
public class BusinessPartnerActivityCreated extends DomainEvent {

	private final Integer businessPartnerActivityId;

	@Builder
	public BusinessPartnerActivityCreated(Integer businessPartnerActivityId) {
		this.businessPartnerActivityId = businessPartnerActivityId;
	}
}