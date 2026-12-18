package at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.AggregateRoot;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DeviceId;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
@Builder(builderMethodName = "reconstitute")
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class DeviceTagAssignment extends AggregateRoot {

	private final Integer id;
	private final DeviceId deviceId;
	private final Integer tagId;

	public static DeviceTagAssignment assign(DeviceId deviceId, Integer tagId, Actor actor) {
		DeviceTagAssignment assignment = new DeviceTagAssignment(null, deviceId, tagId);
		assignment.record(DeviceTagAdded.builder()
			.actor(actor)
			.deviceId(deviceId.value())
			.newDeviceTagId(tagId)
			.build());

		return assignment;
	}
}