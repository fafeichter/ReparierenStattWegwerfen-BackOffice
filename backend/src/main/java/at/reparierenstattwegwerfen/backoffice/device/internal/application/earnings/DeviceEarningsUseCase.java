package at.reparierenstattwegwerfen.backoffice.device.internal.application.earnings;

import java.math.BigDecimal;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
public interface DeviceEarningsUseCase {

	BigDecimal getDeviceEarnings(Integer deviceId);
}