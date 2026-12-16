package at.reparierenstattwegwerfen.backoffice.device.internal.domain.status;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Sortable;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Getter
public class DeviceStatus implements NamedId, Sortable {

	private final Integer id;
	private final DeviceStatusCode code;
	private final String name;
	private final Boolean isEndstatus;
	private final Integer sortOrder;
	private final DeviceStatusClassification deviceStatusClassification;

	@Builder(builderMethodName = "reconstitute")
	private DeviceStatus(Integer id, DeviceStatusCode code, String name, Boolean isEndstatus, Integer sortOrder,
						 DeviceStatusClassification deviceStatusClassification) {
		this.id = id;
		this.code = code;
		this.name = name;
		this.isEndstatus = isEndstatus;
		this.sortOrder = sortOrder;
		this.deviceStatusClassification = deviceStatusClassification;
	}

	public boolean isToFinish() {
		return code != null && code.isToFinish();
	}
}