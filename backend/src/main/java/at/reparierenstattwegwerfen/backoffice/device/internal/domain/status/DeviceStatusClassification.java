package at.reparierenstattwegwerfen.backoffice.device.internal.domain.status;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Getter
public class DeviceStatusClassification implements NamedId {

	private final Integer id;
	private final String name;

	@Builder(builderMethodName = "reconstitute")
	private DeviceStatusClassification(Integer id, String name) {
		this.id = id;
		this.name = name;
	}
}