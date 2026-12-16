package at.reparierenstattwegwerfen.backoffice.device.internal.domain.status;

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
public class DeviceStatus implements NamedId, Sortable {

	private final Integer id;
	private final DeviceStatusCode code;
	private final String name;
	private final Boolean isEndstatus;
	private final Integer sortOrder;
	private final DeviceStatusClassification deviceStatusClassification;

	public boolean isToFinish() {
		return code != null && code.isToFinish();
	}
}