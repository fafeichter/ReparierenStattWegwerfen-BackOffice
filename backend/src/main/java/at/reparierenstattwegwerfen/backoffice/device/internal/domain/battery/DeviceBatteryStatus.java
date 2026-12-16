package at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Sortable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Getter
@Builder(builderMethodName = "reconstitute")
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class DeviceBatteryStatus implements NamedId, Sortable {

	private final Integer id;
	private final String name;
	private final DeviceBatteryStatusCode code;
	private final Integer sortOrder;
}