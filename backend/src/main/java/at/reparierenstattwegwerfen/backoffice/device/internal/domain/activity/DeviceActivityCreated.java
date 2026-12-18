package at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainEvent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 08.12.2026
 */
@Getter
@Builder
@AllArgsConstructor
public class DeviceActivityCreated extends DomainEvent {

	private final Integer deviceActivityId;
}