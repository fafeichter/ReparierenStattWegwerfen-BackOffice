package at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.DomainValidationException;
import lombok.Value;

import static at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusCode.*;

/**
 * @author Fabian Feichter
 * @since 07.07.2026
 */
@Value
public class BatteryHealth {

	private static final int MIN_CAPACITY = 0;
	private static final int MAX_CAPACITY = 100;
	private static final int SERVICE_RECOMMENDED_BELOW_CAPACITY = 80;
	private static final int SERVICE_RECOMMENDED_ABOVE_CYCLES = 1000;
	private static final int NOT_REPLACED_FROM_CAPACITY = 85;

	Integer maximumCapacity;
	Integer cycleCount;

	public BatteryHealth(Integer maximumCapacity, Integer cycleCount) {
		if (maximumCapacity != null && (maximumCapacity < MIN_CAPACITY || maximumCapacity > MAX_CAPACITY)) {
			throw new DomainValidationException("Battery maximum capacity must be between " + MIN_CAPACITY + " and " + MAX_CAPACITY + " but was " + maximumCapacity);
		}
		if (cycleCount != null && cycleCount < 0) {
			throw new DomainValidationException("Battery cycle count must not be negative but was " + cycleCount);
		}
		this.maximumCapacity = maximumCapacity;
		this.cycleCount = cycleCount;
	}

	public DeviceBatteryStatusCode determineStatusCode() {
		if (maximumCapacity == null && cycleCount == null) {
			return null;
		}

		if (maximumCapacity != null && maximumCapacity < SERVICE_RECOMMENDED_BELOW_CAPACITY
			|| cycleCount != null && cycleCount > SERVICE_RECOMMENDED_ABOVE_CYCLES) {
			// "Service empfohlen"
			return REPLACED_SERVICE_RECOMMENDED;
		}

		if (maximumCapacity != null && maximumCapacity >= NOT_REPLACED_FROM_CAPACITY && cycleCount != null) {
			// Nicht getauscht
			return NOT_REPLACED;
		}

		if (maximumCapacity != null) {
			if (maximumCapacity < NOT_REPLACED_FROM_CAPACITY) {
				// Freiwillig getauscht
				return REPLACED_VOLUNTARILY;
			}
		}

		return null;
	}
}