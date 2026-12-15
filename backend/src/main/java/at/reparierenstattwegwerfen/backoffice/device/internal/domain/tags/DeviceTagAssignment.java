package at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.AggregateRoot;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
public class DeviceTagAssignment extends AggregateRoot {

	private final Integer id;
	private final Integer deviceId;
	private final Integer tagId;

	@Builder(builderMethodName = "reconstitute")
	private DeviceTagAssignment(Integer id, Integer deviceId, Integer tagId) {
		this.id = id;
		this.deviceId = deviceId;
		this.tagId = tagId;
	}

	public static DeviceTagAssignment assign(Integer deviceId, Integer tagId, Actor actor) {
		DeviceTagAssignment assignment = new DeviceTagAssignment(null, deviceId, tagId);
		assignment.record(DeviceTagAdded.builder()
			.actor(actor)
			.deviceId(deviceId)
			.newDeviceTagId(tagId)
			.build());
		return assignment;
	}
}