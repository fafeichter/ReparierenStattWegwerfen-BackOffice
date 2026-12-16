package at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery;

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

	Integer maximumCapacity;
	Integer cycleCount;

	public BatteryHealth(Integer maximumCapacity, Integer cycleCount) {
		if (maximumCapacity != null && (maximumCapacity < MIN_CAPACITY || maximumCapacity > MAX_CAPACITY)) {
			throw new IllegalArgumentException("Battery maximum capacity must be between 0 and 100 but was " + maximumCapacity);
		}
		if (cycleCount != null && cycleCount < 0) {
			throw new IllegalArgumentException("Battery cycle count must not be negative but was " + cycleCount);
		}
		this.maximumCapacity = maximumCapacity;
		this.cycleCount = cycleCount;
	}

	public DeviceBatteryStatusCode determineStatusCode() {
		if (maximumCapacity == null && cycleCount == null) {
			return null;
		}

		if (maximumCapacity != null && maximumCapacity < 80 || cycleCount != null && cycleCount > 1000) {
			// "Service empfohlen"
			return REPLACED_SERVICE_RECOMMENDED;
		}

		if (maximumCapacity != null && maximumCapacity >= 85 && cycleCount != null) {
			// Nicht getauscht
			return NOT_REPLACED;
		}

		if (maximumCapacity != null) {
			if (maximumCapacity < 85) {
				// Freiwillig getauscht
				return REPLACED_VOLUNTARILY;
			}
		}

		return null;
	}
}