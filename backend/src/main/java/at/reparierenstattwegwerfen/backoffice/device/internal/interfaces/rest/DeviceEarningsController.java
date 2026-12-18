package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.earnings.DeviceEarningsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

/**
 * @author Fabian Feichter
 * @since 31.10.2026
 */
@RestController
@RequestMapping("/api/devices/{deviceId}/earnings")
@RequiredArgsConstructor
public class DeviceEarningsController {

	private final DeviceEarningsUseCase deviceEarningsUseCase;

	@GetMapping
	public BigDecimal getDeviceEarnings(@PathVariable Integer deviceId) {
		return deviceEarningsUseCase.getDeviceEarnings(deviceId);
	}
}