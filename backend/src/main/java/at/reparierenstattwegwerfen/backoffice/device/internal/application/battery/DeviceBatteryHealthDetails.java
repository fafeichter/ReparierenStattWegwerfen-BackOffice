package at.reparierenstattwegwerfen.backoffice.device.internal.application.battery;

import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 31.12.2026
 */
@Value
@Builder
public class DeviceBatteryHealthDetails {
	Integer maximumCapacity;
	Integer cycleCount;
}