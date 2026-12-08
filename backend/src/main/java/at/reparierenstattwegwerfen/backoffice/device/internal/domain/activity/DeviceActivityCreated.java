package at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity;

import lombok.Builder;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * @author Fabian Feichter
 * @since 08.12.2026
 */
@Getter
public class DeviceActivityCreated extends ApplicationEvent {

	private final Integer deviceActivityId;

	@Builder
	public DeviceActivityCreated(Object source, Integer deviceActivityId) {
		super(source);
		this.deviceActivityId = deviceActivityId;
	}
}