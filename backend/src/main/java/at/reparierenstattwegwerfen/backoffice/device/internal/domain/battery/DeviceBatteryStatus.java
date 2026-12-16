package at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Sortable;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Getter
public class DeviceBatteryStatus implements NamedId, Sortable {

	private final Integer id;
	private final String name;
	private final DeviceBatteryStatusCode code;
	private final Integer sortOrder;

	@Builder(builderMethodName = "reconstitute")
	private DeviceBatteryStatus(Integer id, String name, DeviceBatteryStatusCode code, Integer sortOrder) {
		this.id = id;
		this.name = name;
		this.code = code;
		this.sortOrder = sortOrder;
	}
}