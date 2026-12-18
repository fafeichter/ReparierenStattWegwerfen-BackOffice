package at.reparierenstattwegwerfen.backoffice.device.internal.domain.status;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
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
public class DeviceStatusClassification implements NamedId {

	private final Integer id;
	private final String name;
	private final DeviceStatusClassificationCode code;
}