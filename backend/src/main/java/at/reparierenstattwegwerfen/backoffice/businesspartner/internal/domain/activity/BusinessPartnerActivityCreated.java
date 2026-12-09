package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity;

import lombok.Builder;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * @author Fabian Feichter
 * @since 09.12.2026
 */
@Getter
public class BusinessPartnerActivityCreated extends ApplicationEvent {

	private final Integer businessPartnerActivityId;

	@Builder
	public BusinessPartnerActivityCreated(Object source, Integer businessPartnerActivityId) {
		super(source);
		this.businessPartnerActivityId = businessPartnerActivityId;
	}
}