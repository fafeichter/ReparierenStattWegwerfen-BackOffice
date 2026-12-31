package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import lombok.Builder;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 31.12.2026
 */
@Value
@Builder
public class DeviceBatteryHealthResponse {
	Integer maximumCapacity;
	Integer cycleCount;
}