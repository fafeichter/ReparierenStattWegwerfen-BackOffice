package at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.hardware;

import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class UpdateHardwareConfigCommand {
	Integer modelAppleSiliconId;
	Integer modelAppleSiliconUnifiedMemoryId;
	Integer modelStorageId;
	Integer modelColorId;
}