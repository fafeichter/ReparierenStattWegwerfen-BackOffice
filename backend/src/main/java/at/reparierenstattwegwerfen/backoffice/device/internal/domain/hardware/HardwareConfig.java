package at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware;

import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
public class HardwareConfig {
	Integer appleSiliconId;
	Integer appleSiliconUnifiedMemoryId;
	Integer storageId;
	Integer colorId;

	public static HardwareConfig none() {
		return new HardwareConfig(null, null, null, null);
	}
}