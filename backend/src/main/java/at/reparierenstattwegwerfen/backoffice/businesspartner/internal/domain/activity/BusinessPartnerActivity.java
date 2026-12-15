package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.activity;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
public class BusinessPartnerActivity implements NamedId {

	private final Integer id;
	private final String name;
	private final String actor;
	private final Integer businessPartnerId;
	private final BusinessPartnerActivityType activityType;
	private final LocalDateTime date;

	@Builder(builderMethodName = "reconstitute")
	private BusinessPartnerActivity(Integer id, String name, String actor, Integer businessPartnerId,
									BusinessPartnerActivityType activityType, LocalDateTime date) {
		this.id = id;
		this.name = name;
		this.actor = actor;
		this.businessPartnerId = businessPartnerId;
		this.activityType = activityType;
		this.date = date;
	}

	public static BusinessPartnerActivity record(LocalDateTime date, Actor actor, Integer businessPartnerId,
												 BusinessPartnerActivityType activityType, String name) {
		return new BusinessPartnerActivity(null, name, actor.getUsername(), businessPartnerId, activityType, date);
	}
}