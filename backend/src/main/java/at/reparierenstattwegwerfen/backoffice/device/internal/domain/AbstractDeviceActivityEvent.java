package at.reparierenstattwegwerfen.backoffice.device.internal.domain;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainEvent;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 02.07.2026
 */
@Getter
public abstract class AbstractDeviceActivityEvent extends DomainEvent {

	private final Actor actor;
	private final Integer deviceId;

	public AbstractDeviceActivityEvent(Integer deviceId, Actor actor) {
		this.actor = actor;
		this.deviceId = deviceId;
	}
}