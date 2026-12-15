package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 07.07.2026
 */
@Value
public class BatteryHealthRequest {

	@Min(0)
	@Max(100)
	Integer maximumCapacity;

	@Positive
	Integer cycleCount;

	public BatteryHealthRequest(Integer maximumCapacity, Integer cycleCount) {
		this.maximumCapacity = maximumCapacity;
		this.cycleCount = cycleCount;
	}
}