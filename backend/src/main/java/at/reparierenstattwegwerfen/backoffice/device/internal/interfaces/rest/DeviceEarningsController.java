package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.earnings.DeviceEarningsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
	public Double getDeviceEarnings(@PathVariable Integer deviceId) {
		return deviceEarningsUseCase.getDeviceEarnings(deviceId);
	}
}