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
	private final DeviceStatusClassificationCode code;

	@Builder(builderMethodName = "reconstitute")
	private DeviceStatusClassification(Integer id, String name, DeviceStatusClassificationCode code) {
		this.id = id;
		this.name = name;
		this.code = code;
	}
}