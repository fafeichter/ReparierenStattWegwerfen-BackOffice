package at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Getter
public class DeviceActivity implements NamedId {

	private final Integer id;
	private final String name;
	private final String actor;
	private final Integer deviceId;
	private final DeviceActivityType activityType;
	private final LocalDateTime date;

	@Builder(builderMethodName = "reconstitute")
	private DeviceActivity(Integer id, String name, String actor, Integer deviceId, DeviceActivityType activityType,
						   LocalDateTime date) {
		this.id = id;
		this.name = name;
		this.actor = actor;
		this.deviceId = deviceId;
		this.activityType = activityType;
		this.date = date;
	}

	public static DeviceActivity record(Integer deviceId, Actor actor, LocalDateTime occurredAt,
										DeviceActivityType activityType, String name) {
		return new DeviceActivity(null, name, actor.getUsername(), deviceId, activityType, occurredAt);
	}
}