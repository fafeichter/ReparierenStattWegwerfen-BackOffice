package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address;

import at.reparierenstattwegwerfen.backoffice.crossdomainevent.PreciseTimestampedApplicationEvent;
import lombok.Getter;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * @author Fabian Feichter
 * @since 19.09.2026
 */
@Getter
public abstract class AbstractBusinessPartnerActivityEvent extends PreciseTimestampedApplicationEvent {

	private final UserDetails actor;
	private final Integer businessPartnerId;

	public AbstractBusinessPartnerActivityEvent(Object source, Integer businessPartnerId, UserDetails actor) {
		super(source);
		this.actor = actor;
		this.businessPartnerId = businessPartnerId;
	}
}