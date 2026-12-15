package at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.device.internal.application.port.in.buying.DeviceBuyingDetailsUseCase;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.dtos.DeviceBuyingDetailsResponse;
import at.reparierenstattwegwerfen.backoffice.device.internal.interfaces.mapper.DeviceDetailsRestMapper;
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

	private final DeviceBuyingDetailsUseCase buyingDetailsUseCase;
	private final DeviceDetailsRestMapper mapper;

	@GetMapping("/buying")
	public DeviceBuyingDetailsResponse getDeviceBuyingDetails(@PathVariable Integer deviceId) {
		return mapper.toResponse(buyingDetailsUseCase.getDeviceBuyingDetails(deviceId));
	}
}