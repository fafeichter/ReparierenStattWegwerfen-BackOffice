package at.reparierenstattwegwerfen.backoffice.device.internal.domain.activity;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 12.10.2026
 */
@Getter
public class DeviceActivityType implements NamedId {

	private final Integer id;
	private final String name;
	private final DeviceActivityTypeCode code;

	@Builder(builderMethodName = "reconstitute")
	private DeviceActivityType(Integer id, String name, DeviceActivityTypeCode code) {
		this.id = id;
		this.name = name;
		this.code = code;
	}
}