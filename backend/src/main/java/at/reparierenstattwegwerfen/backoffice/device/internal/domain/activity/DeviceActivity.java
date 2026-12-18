package at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Getter
@Builder(builderMethodName = "reconstitute")
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class DeviceActivity implements NamedId {

	private final Integer id;
	private final String name;
	private final String actor;
	private final DeviceId deviceId;
	private final DeviceActivityType activityType;
	private final LocalDateTime date;

	public static DeviceActivity record(DeviceId deviceId, Actor actor, LocalDateTime occurredAt,
										DeviceActivityType activityType, String name) {
		return new DeviceActivity(null, name, actor.getUsername(), deviceId, activityType, occurredAt);
	}
}