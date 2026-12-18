package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
@Builder(builderMethodName = "reconstitute")
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class BusinessPartnerActivity implements NamedId {

	private final Integer id;
	private final String name;
	private final String actor;
	private final BusinessPartnerId businessPartnerId;
	private final BusinessPartnerActivityType activityType;
	private final LocalDateTime date;

	public static BusinessPartnerActivity record(LocalDateTime date, Actor actor, BusinessPartnerId businessPartnerId,
												 BusinessPartnerActivityType activityType, String name) {
		return new BusinessPartnerActivity(null, name, actor.getUsername(), businessPartnerId, activityType, date);
	}
}