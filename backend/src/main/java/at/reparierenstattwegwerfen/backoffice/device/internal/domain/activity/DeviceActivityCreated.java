package at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity;

import lombok.Builder;
import lombok.Getter;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainEvent;

/**
 * @author Fabian Feichter
 * @since 08.12.2026
 */
@Getter
public class DeviceActivityCreated extends DomainEvent {

	private final Integer deviceActivityId;

	@Builder
	public DeviceActivityCreated(Integer deviceActivityId) {
		this.deviceActivityId = deviceActivityId;
	}
}