package at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery;

import lombok.Value;

/**
 * @author Fabian Feichter
 * @since 07.07.2026
 */
@Value
public class BatteryHealth {
	Integer maximumCapacity;
	Integer cycleCount;

	public Integer determineStatusId() {
		if (maximumCapacity == null && cycleCount == null) {
			return null;
		}

		if (maximumCapacity != null && maximumCapacity < 80 || cycleCount != null && cycleCount > 1000) {
			// "Service empfohlen"
			return 2;
		}

		if (maximumCapacity != null && maximumCapacity >= 85 && cycleCount != null) {
			// Nicht getauscht
			return 1;
		}

		if (maximumCapacity != null) {
			if (maximumCapacity < 85) {
				// Freiwillig getauscht
				return 4;
			}
		}

		return null;
	}
}