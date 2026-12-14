package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.domain.buying.DeviceBuyingDetailsService;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceBuyingDetailsDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Fabian Feichter
 * @since 14.12.2026
 */
@RestController
@RequestMapping("/api/devices/{deviceId}")
@RequiredArgsConstructor
public class DeviceBuyingController {

	private final DeviceBuyingDetailsService buyingDetailsService;

	@GetMapping("/buying")
	public DeviceBuyingDetailsDto getDeviceBuyingDetails(@PathVariable Integer deviceId) {
		return buyingDetailsService.getDeviceBuyingDetails(deviceId);
	}
}